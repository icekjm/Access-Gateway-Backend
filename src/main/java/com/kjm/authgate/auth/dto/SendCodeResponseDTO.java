package com.kjm.authgate.auth.dto;

public class SendCodeResponseDTO {
    private boolean success;
    private String message;

    public SendCodeResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
