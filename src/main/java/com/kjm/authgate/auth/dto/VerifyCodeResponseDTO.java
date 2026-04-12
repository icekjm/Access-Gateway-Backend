package com.kjm.authgate.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class VerifyCodeResponseDTO {

    private boolean success;
    private String message;
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";

    public VerifyCodeResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public VerifyCodeResponseDTO(boolean success, String message,
                                 String accessToken, String refreshToken) {
        this.success = success;
        this.message = message;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
    }


}
