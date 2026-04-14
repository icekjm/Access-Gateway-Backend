package com.kjm.authgate.board.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
public class BoardInsertResVO {

    private final Long postNo;
    private final String createdAt;

    @Builder
    public BoardInsertResVO(Long postNo, String createdAt) {
        this.postNo = postNo;
        this.createdAt = createdAt;

    }


}
