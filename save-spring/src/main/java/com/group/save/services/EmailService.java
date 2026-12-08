package com.group.save.services;

public interface EmailService {
    void sendResetEmail(String to, String token);
}
