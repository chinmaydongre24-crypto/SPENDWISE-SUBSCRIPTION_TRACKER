package com.spendwise.auth.dto;

public record CsrfResponse(String token, String headerName) {
}
