package com.tripsync.user.service;

import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminBootstrapService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void createInitialAdmin(String email,String password,String fullName)
    {
        if(email==null || email.isEmpty() ){
            throw new IllegalArgumentException("Admin Email is required");
        }
        if(password==null || password.isEmpty() ){
            throw new IllegalArgumentException("Admin Password is required");
        }
        if(fullName==null || fullName.isEmpty() ){
            throw new IllegalArgumentException("Admin Full Name is required");
        }
        String normalizeEmail = email.trim().toLowerCase();
        var existingUser = userRepository.findByEmail(normalizeEmail);
        if(existingUser.isPresent())
        {
            if(existingUser.get().getRole()!= Role.ADMIN) {
                throw new IllegalArgumentException("Email already belongs to a non-admin account. "+"No role changes were made. ");
            }
            return;

        }
        User admin=new User();
        admin.setFullName(fullName);
        admin.setEmail(normalizeEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }
}
