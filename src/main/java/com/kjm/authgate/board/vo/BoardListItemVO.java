package com.kjm.authgate.board.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class BoardListItemVO {
    private Long postNo;
    private String userId;
    private String applyStatus;
    private String applyStatusNm;
    private Long fnNo;
    private String fnNm;
    private String title;
    private String content;
    private LocalDateTime regDt;
}
