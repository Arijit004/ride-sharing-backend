package com.rsb.user.dto;

import lombok.Data;

@Data
public class TokenResponse {
    private String access_token;
    private String refresh_token;
    private Long expires_in;
    private String token_type;
}
