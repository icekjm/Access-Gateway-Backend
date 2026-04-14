package com.kjm.authgate.board.service;

import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.vo.BoardInsertResVO;

public interface BoardService {

    BoardInsertResVO insertPost(BoardInsertReqDTO boardInsertReqDTO);

}
