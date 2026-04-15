package com.kjm.authgate.board.controller;

import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.dto.BoardSearchReqDTO;
import com.kjm.authgate.board.service.BoardService;
import com.kjm.authgate.board.vo.BoardInsertResVO;
import com.kjm.authgate.board.vo.BoardListResVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/posts")
    public ResponseEntity<BoardListResVO> getPosts(@ModelAttribute BoardSearchReqDTO dto) {

        BoardListResVO vo = null;

        vo = boardService.getPosts(dto);

        return ResponseEntity.ok(vo);

    }


}
