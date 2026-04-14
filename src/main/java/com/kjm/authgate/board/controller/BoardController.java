package com.kjm.authgate.board.controller;

import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.service.BoardService;
import com.kjm.authgate.board.vo.BoardInsertResVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @PostMapping("/posts")
    public ResponseEntity<BoardInsertResVO> insertPosts(
            @Valid @RequestBody BoardInsertReqDTO boardInsertReqDTO
    ) {
        return ResponseEntity.ok(boardService.insertPost(boardInsertReqDTO));
    }

}
