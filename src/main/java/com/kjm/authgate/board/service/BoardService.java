package com.kjm.authgate.board.service;

import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.dto.BoardSearchReqDTO;
import com.kjm.authgate.board.vo.BoardDetailResVO;
import com.kjm.authgate.board.vo.BoardInsertResVO;
import com.kjm.authgate.board.vo.BoardListResVO;

public interface BoardService {

    BoardInsertResVO insertPost(BoardInsertReqDTO boardInsertReqDTO);

    BoardListResVO getPosts(BoardSearchReqDTO dto);

    BoardDetailResVO getDetailPost(Long postNo);
}
