package com.kjm.authgate.board.vo;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
public class BoardListResVO {

    private final List<BoardListItemVO> postList;
    private final Long totalCount;
    private final int page;
    private final int pageSize;

    @Builder
    public BoardListResVO(List<BoardListItemVO> postList,
                          Long totalCount,
                          int page,
                          int pageSize
    ) {
        this.postList = postList;
        this.totalCount = totalCount;
        this.page = page;
        this.pageSize = pageSize;
    }

}
