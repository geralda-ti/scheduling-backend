/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.ExportScheduleDto;
import com.academics.scheduling.service.ExportScheduleService;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExportScheduleServiceImpl implements ExportScheduleService {

    @Override
    public InputStream exportToExcel(List<ExportScheduleDto> scheduleList) {
        System.out.println("Schedule List:");
        scheduleList.forEach(dto -> {
            System.out.println(dto.getClassName() + " - " + dto.getDay() + " - " + dto.getPeriod() + " - " + dto.getTeacherSubjectCode());
        });
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Jadwal");
            
            String semester = scheduleList.get(0).getSemester();
            String academicYear = scheduleList.get(0).getAcademicYear();
            
            // Buat title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("JADWAL PELAJARAN SMP N 1 TONDANO SEMESTER " + semester + " TP. " + academicYear);
            titleCell.setCellStyle(getTitleCellStyle(workbook));

            // Merge judul
            int colStart = 0;
            int colEnd = 1 + 42;
            CellRangeAddress mergedTitle = new CellRangeAddress(0, 0, colStart, colEnd);
            sheet.addMergedRegion(mergedTitle);

            // Terapkan style ke semua cell dalam merge
            for (int col = colStart + 1; col <= colEnd; col++) {
                Cell extraCell = titleRow.createCell(col);
                extraCell.setCellStyle(getTitleCellStyle(workbook));
            }

            // Konfigurasi hari dan period
            Map<String, Integer> maxPeriodsPerDay = Map.of(
                    "Senin", 8,
                    "Selasa", 9,
                    "Rabu", 9,
                    "Kamis", 9,
                    "Jumat", 6
            );
            List<String> days = List.of("Senin", "Selasa", "Rabu", "Kamis", "Jumat");

            int rowIdx = 1;
            rowIdx = writeDayAndPeriodHeaders(sheet, rowIdx, days, maxPeriodsPerDay);

            // Data: grup berdasarkan className dan day
            List<String> allClasses = scheduleList.stream()
                    .map(ExportScheduleDto::getClassName)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());

            Map<String, Map<String, Map<Integer, String>>> scheduleMap = new HashMap<>();

            for (ExportScheduleDto dto : scheduleList) {
                scheduleMap
                        .computeIfAbsent(dto.getClassName(), k -> new HashMap<>())
                        .computeIfAbsent(dto.getDay(), k -> new HashMap<>())
                        .put(dto.getPeriod(), dto.getTeacherSubjectCode());
            }

            // Isi jadwal per kelas
            String prevTingkat = null;

            String prevTingkatUpacara = null; // untuk tracking tingkat yang sudah ada kolom Upacara
            int startRowUpacara = -1; // awal baris merge Upacara
            int mergeRowCount = 0; // jumlah baris untuk merge Upacara

            for (int i = 0; i < allClasses.size(); i++) {
                String className = allClasses.get(i);
                String currentTingkat = getTingkatFromClassName(className);

                // Jika tingkat berubah dan bukan tingkat pertama, tulis header hari dan periode lagi
                if (prevTingkat != null && !prevTingkat.equals(currentTingkat)) {
                    rowIdx = writeDayAndPeriodHeaders(sheet, rowIdx, days, maxPeriodsPerDay);

                    // Reset tracking Upacara untuk tingkat baru
                    prevTingkatUpacara = null;
                    startRowUpacara = -1;
                    mergeRowCount = 0;
                }

                // Jika tingkat Upacara berbeda dari currentTingkat, mulai proses merge
                if (!currentTingkat.equals(prevTingkatUpacara)) {
                    // Hitung berapa kelas yang punya tingkat sama (mulai dari i)
                    int countSameTingkat = 0;
                    for (int j = i; j < allClasses.size(); j++) {
                        if (getTingkatFromClassName(allClasses.get(j)).equals(currentTingkat)) {
                            countSameTingkat++;
                        } else {
                            break;
                        }
                    }
                    // Ingat posisi baris startUpacara
                    startRowUpacara = rowIdx;

                    // Buat row baru dulu
                    Row row = sheet.createRow(rowIdx++);
                    // Buat cell Upacara di kolom 1 (index 1)
                    Cell upacaraCell = row.createCell(1);
                    upacaraCell.setCellValue("U\nP\nA\nC\nA\nR\nA");
                    upacaraCell.setCellStyle(getVerticalUpacaraStyle(sheet.getWorkbook()));

                    // Merge vertical untuk kolom Upacara dari startRow sampai startRow + countSameTingkat - 1
                    sheet.addMergedRegion(new CellRangeAddress(
                            startRowUpacara, 
                            startRowUpacara + countSameTingkat - 1, 
                            1, 1));

                    // Tuliskan nama kelas di kolom 0
                    Cell classNameCell = row.createCell(0);
                    classNameCell.setCellValue(className);
                    classNameCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

                    // Tulis jadwal hari dan periode mulai kolom 2 karena kolom 1 sudah Upacara
                    int col = 2;
                    for (String day : days) {
                        if (day.equals("Jumat")) {
                            // tambahkan kolom Ibadah
                            Cell ibadahCell = row.createCell(col);
                            ibadahCell.setCellValue("I\nB\nA\nD\nA\nH");
                            ibadahCell.setCellStyle(getVerticalUpacaraStyle(sheet.getWorkbook()));

                            // merge vertikal sepanjang jumlah kelas di tingkat ini
                            sheet.addMergedRegion(new CellRangeAddress(
                                row.getRowNum(), 
                                row.getRowNum() + countSameTingkat - 1, 
                                col, col
                            ));

                            col++;
                        }
                        int max = maxPeriodsPerDay.get(day);
                        for (int period = 1; period <= max; period++) {
                            String code = "";
                            if (scheduleMap.containsKey(className)) {
                                Map<String, Map<Integer, String>> dayMap = scheduleMap.get(className);
                                if (dayMap.containsKey(day)) {
                                    Map<Integer, String> periodMap = dayMap.get(day);
                                    code = periodMap.getOrDefault(period, "");
                                }
                            }
                            Cell cell = row.createCell(col++);
                            if (code != null && !code.isEmpty()) {
                                String[] parts = code.split("-");
                                String teacherCode = parts[0];
                                String subjectCode = parts.length > 1 ? parts[1] : "";

                                cell.setCellValue(teacherCode);
                                cell.setCellStyle(getSubjectCellStyle(sheet.getWorkbook(), subjectCode));
                            } else {
                                cell.setCellValue("");
                                cell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
                            }
                        }
                    }

                    // Update tracking
                    prevTingkatUpacara = currentTingkat;
                    prevTingkat = currentTingkat;

                    // Baris sudah ditambah, lanjut ke kelas berikutnya
                    // Karena sudah buat row, lanjut ke next iteration
                    continue;
                }

                // Jika tingkat sama dengan prevTingkatUpacara (kelas berikutnya dengan tingkat sama)
                // buat row biasa tanpa cell Upacara
                Row row = sheet.createRow(rowIdx++);
                Cell classNameCell = row.createCell(0);
                classNameCell.setCellValue(className);
                classNameCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

                // Kolom jadwal mulai dari kolom 2 karena kolom 1 reserved untuk Upacara yang sudah di merge
                int col = 2;
                for (String day : days) {
                    if (day.equals("Jumat")) {
                        // sisipkan cell kosong untuk Ibadah (karena merge vertikal sudah di kelas pertama)
                        Cell ibadahCell = row.createCell(col++);
                        ibadahCell.setCellValue("");
                        ibadahCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
                    }
                    int max = maxPeriodsPerDay.get(day);                    
                    for (int period = 1; period <= max; period++) {
                        String code = "";
                        if (scheduleMap.containsKey(className)) {
                            Map<String, Map<Integer, String>> dayMap = scheduleMap.get(className);
                            if (dayMap.containsKey(day)) {
                                Map<Integer, String> periodMap = dayMap.get(day);
                                code = periodMap.getOrDefault(period, "");
                            }
                        }
                        Cell cell = row.createCell(col++);
                        if (code != null && !code.isEmpty()) {
                            String[] parts = code.split("-");
                            String teacherCode = parts[0];
                            String subjectCode = parts.length > 1 ? parts[1] : "";

                            cell.setCellValue(teacherCode);
                            cell.setCellStyle(getSubjectCellStyle(sheet.getWorkbook(), subjectCode));
                        } else {
                            cell.setCellValue("");
                            cell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
                        }
                    }
                }
                prevTingkat = currentTingkat;
            }
            
            rowIdx += 2;
            int totalTableCols = 2 + maxPeriodsPerDay.values().stream().mapToInt(Integer::intValue).sum();
//            int legendColStart = totalTableCols - 8;
            int legendColStart = 0;

            // Buat judul legend
            Row legendTitle = sheet.createRow(rowIdx++);
            Cell legendCell = legendTitle.createCell(legendColStart);
            legendCell.setCellValue("KETERANGAN WARNA :");
            legendCell.setCellStyle(getLegendCellStyle(workbook));

            // Merge agar teks panjang tidak ubah ukuran kolom
            sheet.addMergedRegion(new CellRangeAddress(
                    legendTitle.getRowNum(),
                    legendTitle.getRowNum(),
                    legendColStart,
                    legendColStart + 5
//                    totalTableCols - 1 // merge sampai kolom terakhir tabel
            ));

            // Isi daftar warna di bawah tabel, rata kanan
            for (Map.Entry<String, Short> entry : subjectColorMap.entrySet()) {
                Row legendRow = sheet.createRow(rowIdx++);

                // Kolom warna
                Cell colorCell = legendRow.createCell(legendColStart);
                CellStyle style = workbook.createCellStyle();
                style.setFillForegroundColor(entry.getValue());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                colorCell.setCellStyle(style);

                // Kode mapel
                Cell codeCell = legendRow.createCell(legendColStart + 1);
                codeCell.setCellValue(entry.getKey().toUpperCase()); 
                codeCell.setCellStyle(getLegendCellStyle(workbook));

                // Nama mapel
                int textColStart = legendColStart + 2;
                int textColEnd = totalTableCols - 1;
                Cell textCell = legendRow.createCell(textColStart);
                textCell.setCellValue(getSubjectName(entry.getKey()).toUpperCase());
                textCell.setCellStyle(getLegendCellStyle(workbook));

                // Merge sel untuk nama mapel
                sheet.addMergedRegion(new CellRangeAddress(
                        legendRow.getRowNum(),
                        legendRow.getRowNum(),
                        textColStart,
                        textColStart + 5                        
                ));
            }

            // Autosize kolom
            int totalCols = 2; // kolom Kelas + Upacara
            for (String day : days) {
                if (day.equals("Jumat")) {
                    totalCols += 1; // kolom Ibadah
                }
                totalCols += maxPeriodsPerDay.get(day); // semua period hari tsb
            }

            // Auto-size semua kolom
            for (int i = 0; i < totalCols; i++) {
                sheet.autoSizeColumn(i);
            }
            
            sheet.setColumnWidth(1, 3 * 256);
            
            int colIbadah = 0;
            int colIndex = 2;
            for (String day : days) {
                if (day.equals("Jumat")) {
                    colIbadah = colIndex; // posisi kolom Ibadah
                    break;
                }
                colIndex += maxPeriodsPerDay.get(day);
            }

            // Atur lebar kolom Ibadah lebih besar, misalnya 8 karakter
            if (colIbadah > 0) {
                sheet.setColumnWidth(colIbadah, 3 * 256);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Gagal membuat file Excel", e);
        }
    }

    private int writeDayAndPeriodHeaders(Sheet sheet, int startRow,
                                         List<String> days,
                                         Map<String, Integer> maxPeriodsPerDay) {
        // Hari
        Row dayRow = sheet.createRow(startRow);
        Cell dayCell = dayRow.createCell(0);
        dayCell.setCellValue("HARI");
        dayCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

        // Tambah kolom Upacara di kolom 1 (kosong / header "Upacara")
        Cell upacaraHeader = dayRow.createCell(1);
        upacaraHeader.setCellValue("");
        upacaraHeader.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

        int colIndex = 2; // mulai dari kolom 2 setelah Upacara
        for (String day : days) {
            int span = maxPeriodsPerDay.get(day);

            int colStart;
            int colEnd;
            if (day.equals("Senin")) {
                // Senin: merge termasuk kolom Upacara (kolom 1)
                colStart = 1;
                colEnd = 1 + span;
                colIndex = colEnd + 1;
            } else if (day.equals("Jumat")) {
                // Jumat: kita sisipkan 1 kolom ekstra (Ibadah) sebelum period 1
                colStart = colIndex;
                colEnd = colIndex + span; // +1 untuk kolom Ibadah
                colIndex = colEnd + 1;
            } else {
                colStart = colIndex;
                colEnd = colIndex + span - 1;
                colIndex += span;
            }

            // Merge cell untuk nama hari
            sheet.addMergedRegion(new CellRangeAddress(startRow, startRow, colStart, colEnd));

            // Set value hanya di cell pertama
            Cell mergedDayCell = dayRow.createCell(colStart);
            mergedDayCell.setCellValue(day.toUpperCase());
            mergedDayCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

            // Terapkan border/style ke semua cell dalam merge
            for (int col = colStart + 1; col <= colEnd; col++) {
                Cell extraCell = dayRow.createCell(col);
                extraCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
            }
        }

        // Periode
        Row periodRow = sheet.createRow(startRow + 1);
        Cell periodCell = periodRow.createCell(0);
        periodCell.setCellValue("KELAS");
        periodCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

        // Header Upacara di periode baris juga kolom 1
        Cell upacaraPeriodHeader = periodRow.createCell(1);
        upacaraPeriodHeader.setCellValue("");
        upacaraPeriodHeader.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));

        colIndex = 2;
        for (String day : days) {
            int max = maxPeriodsPerDay.get(day);
            if (day.equals("Jumat")) {
                // sisipkan satu kolom sebelum period 1
                Cell ibadahHeader = periodRow.createCell(colIndex++);
                ibadahHeader.setCellValue(""); // kosong, karena isi nanti merge di row data
                ibadahHeader.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
            }

            for (int i = 1; i <= max; i++) {
                Cell periodNumCell = periodRow.createCell(colIndex++);
                periodNumCell.setCellValue(i);
                periodNumCell.setCellStyle(getCenterCellStyle(sheet.getWorkbook()));
            }
        }

        // Return baris selanjutnya setelah header
        return startRow + 2;
    }

    // Helper untuk ekstrak tingkat dari nama kelas, sesuaikan format className jika beda
    private String getTingkatFromClassName(String className) {
        // Misal kelas "7A", "8B" -> ambil karakter pertama
        if (className != null && className.length() > 0) {
            char c = className.charAt(0);
            if (Character.isDigit(c)) {
                return String.valueOf(c);
            }
        }
        return ""; // fallback jika format beda
    }

    // Mengembalikan gaya sel untuk rata tengah
    private CellStyle getCenterCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        Font font = getDefaultFont(workbook, (short)8, false); // 9pt normal
        style.setFont(font);
    
        addBorders(style);
        return style;
    }
    
    private CellStyle getVerticalUpacaraStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true); // supaya newline ditampilkan
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        Font font = getDefaultFont(workbook, (short)8, false); // 9pt normal
        style.setFont(font);

        addBorders(style);
        return style;
    }

    // Mengembalikan gaya sel untuk judul
    private CellStyle getTitleCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        Font font = getDefaultFont(workbook, (short)14, false); // judul tetap lebih besar
        style.setFont(font);

        addBorders(style);
        return style;
    }
    
    private static final Map<String, Short> subjectColorMap = new HashMap<>();
    static {
        subjectColorMap.put("IND", IndexedColors.AQUA.getIndex());
        subjectColorMap.put("ING", IndexedColors.LIGHT_BLUE.getIndex());
        subjectColorMap.put("MTK", IndexedColors.LIGHT_GREEN.getIndex());
        subjectColorMap.put("IPA", IndexedColors.ROSE.getIndex());
        subjectColorMap.put("IPS", IndexedColors.ORANGE.getIndex());
        subjectColorMap.put("MUL", IndexedColors.YELLOW.getIndex());
        subjectColorMap.put("IF", IndexedColors.LAVENDER.getIndex());
        subjectColorMap.put("PJK", IndexedColors.TAN.getIndex());
        subjectColorMap.put("PKN", IndexedColors.LIME.getIndex());
        subjectColorMap.put("SBK", IndexedColors.GREY_25_PERCENT.getIndex());
        subjectColorMap.put("AG", IndexedColors.LIGHT_YELLOW.getIndex());
    }
    
    private CellStyle getSubjectCellStyle(Workbook workbook, String subjectCode) {
        CellStyle style = getCenterCellStyle(workbook);
        if (subjectCode != null && subjectColorMap.containsKey(subjectCode)) {
            style.setFillForegroundColor(subjectColorMap.get(subjectCode));
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        return style;
    }
    
    private String getSubjectName(String code) {
        return switch (code) {
            case "IND" -> "Bahasa Indonesia";
            case "ING" -> "Bahasa Inggris";
            case "MTK" -> "Matematika";
            case "IPA" -> "Ilmu Pengetahuan Alam";
            case "IPS" -> "Ilmu Pengetahuan Sosial";
            case "PJK" -> "Penjaskes";
            case "PKN" -> "Pendidikan Kewarganegaraan";
            case "AG" -> "Pendidikan Agama";
            case "MUL" -> "Muatan Lokal";
            case "IF" -> "Informatika";
            case "SBK" -> "Seni Budaya";
            default -> code;
        };
    }
    
    private void addBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
    
    private Font getDefaultFont(Workbook workbook, short size, boolean bold) {
        Font font = workbook.createFont();
        font.setFontHeightInPoints(size);
        font.setBold(bold);
        return font;
    }
    
    private CellStyle getLegendCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = getDefaultFont(workbook, (short)8, false); // kecil, non-bold
        style.setFont(font);

        return style;
    }
    
}
