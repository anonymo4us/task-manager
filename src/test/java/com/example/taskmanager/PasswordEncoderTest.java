package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordEncoderTest {

    @Test
    void shouldEncodePassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "test12345";
        String encodedPassword = encoder.encode(rawPassword);

        System.out.println(encodedPassword);

        System.out.println(encoder.matches(rawPassword, encodedPassword));
    }
}