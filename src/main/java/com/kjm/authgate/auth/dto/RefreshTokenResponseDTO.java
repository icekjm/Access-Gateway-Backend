package com.kjm.authgate.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RefreshTokenResponseDTO {

    private boolean success;
    private String message;
    private String accessToken;

}
