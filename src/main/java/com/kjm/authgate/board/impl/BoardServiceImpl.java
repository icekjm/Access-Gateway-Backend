package com.kjm.authgate.board.impl;

import com.kjm.authgate.auth.repository.AuthCloudUserRepository;
import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.entity.Board;
import com.kjm.authgate.board.repository.BoardRepository;
import com.kjm.authgate.board.service.BoardService;
import com.kjm.authgate.board.vo.BoardInsertResVO;
import com.kjm.authgate.exception.BadRequestException;
import com.kjm.authgate.exception.InternalServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final AuthCloudUserRepository authCloudUserRepository;

    @Override
    @Transactional("cmctTransactionManager")
    public BoardInsertResVO insertPost(BoardInsertReqDTO boardInsertReqDTO) {

        Board entity = Board.builder()
                .userId(boardInsertReqDTO.getUserId())
                .fnNo(boardInsertReqDTO.getFnNo())
                .title(boardInsertReqDTO.getTitle())
                .content(boardInsertReqDTO.getContent())
                .build();

        try {
            boardRepository.save(entity);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("요청 값이 유효하지 않습니다. 입력값을 다시 확인해주세요");
        } catch (DataAccessException e) {
            log.error("게시글 등록 실패: {}", e.getMessage(), e);
            throw new InternalServerException("시스템 오류로 게시글 등록에 실패했습니다. 잠시 후 다시 시도하세요");
        }

        return BoardInsertResVO.builder()
                .postNo(entity.getPostNo())
                .createdAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .build();
    }

}
