package com.kjm.authgate.auth.dto;


public class VerifyCodeRequestDTO {
    private String conDevice;
    private String code;

    public VerifyCodeRequestDTO(String conDevice, String code) {
        this.conDevice = conDevice;
        this.code = code;
    }

    public String getConDevice() {
        return conDevice;
    }

    public String getCode() {
        return code;
    }
}
