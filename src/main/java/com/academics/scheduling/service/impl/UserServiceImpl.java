/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.entity.User;
import com.academics.scheduling.repository.UserRepository;
import com.academics.scheduling.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void changePassword(String username, String currentPassword, String newPassword) {
        // Cari user berdasarkan username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan"));

        String storedPassword = user.getPassword();
        boolean passwordValid;

        // Cek apakah password sudah dalam format BCrypt
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            // Password sudah BCrypt → cocokkan pakai BCryptPasswordEncoder
            passwordValid = passwordEncoder.matches(currentPassword, storedPassword);
        } else {
            // Password masih plain text → cocokkan langsung
            passwordValid = storedPassword.equals(currentPassword);
        }

        if (!passwordValid) {
            throw new IllegalArgumentException("Password saat ini salah");
        }

        // Encode password baru selalu dengan BCrypt
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
}
