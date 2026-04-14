package com.kjm.authgate.board.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardSearchReqDTO {

    private String searchType;
    private String searchValue;
    private int page = 0;
    private int pageSize = 10;
}
