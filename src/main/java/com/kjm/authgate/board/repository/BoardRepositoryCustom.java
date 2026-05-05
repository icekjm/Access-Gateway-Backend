package com.kjm.authgate.board.repository;


import com.kjm.authgate.board.dto.BoardSearchReqDTO;
import com.kjm.authgate.board.vo.BoardDetailResVO;
import com.kjm.authgate.board.vo.BoardListItemVO;

import java.util.List;

public interface BoardRepositoryCustom {
    List<BoardListItemVO> searchPosts(BoardSearchReqDTO dto);

    long countPosts(BoardSearchReqDTO dto);

    BoardDetailResVO findDetailPost(Long postNo);
}
