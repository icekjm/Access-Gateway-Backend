package com.kjm.authgate.board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardInsertReqDTO {

    @NotBlank
    private String userId;

    @NotNull
    private Long fnNo;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

}
