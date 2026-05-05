package com.kjm.authgate.board.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BoardDetailResVO {

    private Long postNo;
    private String fnNm;
    private String applyStatus;
    private String applyStatusNm;
    private String title;
    private String content;
    private String userId;
    private LocalDateTime regDt;
}
