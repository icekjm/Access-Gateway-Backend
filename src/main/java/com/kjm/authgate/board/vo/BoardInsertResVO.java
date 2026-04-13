package com.kjm.authgate.board.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
public class BoardInsertResVO {

    private final Long postNo;

    @Builder
    public BoardInsertResVO(Long postNo) {
        this.postNo = postNo;
    }


}
