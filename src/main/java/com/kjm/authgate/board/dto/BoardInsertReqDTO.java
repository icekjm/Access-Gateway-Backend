package com.kjm.authgate.board.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardInsertReqDTO {

    @NotBlank
    private String fnNo;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

}
