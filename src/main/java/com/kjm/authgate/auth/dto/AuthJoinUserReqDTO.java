package com.kjm.authgate.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthJoinUserReqDTO {

    @NotBlank
    private String userId;

    @NotBlank
    private String pwd;

    @NotBlank
    private String userName;

    @NotBlank
    private String userPhone;

    @Email
    @NotBlank
    private String emailAddress;

    @NotBlank
    private String role;

    @NotBlank
    private String applyStatus;

}
