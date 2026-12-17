package com.pavel.library_management.dto;

public record LoginResponse(String message, Long userId, String email, String role) {
}
