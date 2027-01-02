package com.minibank.minibank.dto;

public record LoginResponse(String token, UserResponse user) {
}