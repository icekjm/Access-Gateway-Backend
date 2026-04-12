package com.kjm.authgate.auth.dto;

public class SendcodeRequestDTO {
    private String method;
    private String conDevice;
    private String userId;
    private String gaNo;

    public SendcodeRequestDTO(String method, String conDevice, String userId, String gaNo) {
        this.method = method;
        this.conDevice = conDevice;
        this.userId = userId;
        this.gaNo = gaNo;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getConDevice() {
        return conDevice;
    }

    public void setConDevice(String conDevice) {
        this.conDevice = conDevice;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getGaNo() {
        return gaNo;
    }

    public void setGaNo(String gaNo) {
        this.gaNo = gaNo;
    }
}
