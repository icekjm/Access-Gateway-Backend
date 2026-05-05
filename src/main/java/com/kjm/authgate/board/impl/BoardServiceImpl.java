package com.kjm.authgate.board.impl;

import com.kjm.authgate.auth.entity.CloudUser;
import com.kjm.authgate.auth.repository.AuthCloudUserRepository;
import com.kjm.authgate.board.dto.BoardInsertReqDTO;
import com.kjm.authgate.board.dto.BoardSearchReqDTO;
import com.kjm.authgate.board.entity.Board;
import com.kjm.authgate.board.repository.BoardRepository;
import com.kjm.authgate.board.service.BoardService;
import com.kjm.authgate.board.vo.BoardDetailResVO;
import com.kjm.authgate.board.vo.BoardInsertResVO;
import com.kjm.authgate.board.vo.BoardListItemVO;
import com.kjm.authgate.board.vo.BoardListResVO;
import com.kjm.authgate.exception.BadRequestException;
import com.kjm.authgate.exception.InternalServerException;
import com.kjm.authgate.frm.repository.FnRepository;
import com.kjm.authgate.user.domain.ApplyStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final AuthCloudUserRepository authCloudUserRepository;
    private final FnRepository fnRepository;

    @Override
    @Transactional("cmctTransactionManager")
    public BoardInsertResVO insertPost(BoardInsertReqDTO boardInsertReqDTO) {

        Board entity = Board.builder()
                .userId(boardInsertReqDTO.getUserId())
                .fnInfo(fnRepository.getReferenceById(boardInsertReqDTO.getFnNo()))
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

    @Override
    @Transactional(value = "cmctTransactionManager", readOnly = true)
    public BoardListResVO getPosts(BoardSearchReqDTO dto) {

        //1.게시판과 기능테이블 조인하여 해당 게시글 가져오기
        List<BoardListItemVO> postList = boardRepository.searchPosts(dto);
        long totalCounts = boardRepository.countPosts(dto);

        //2.유저별 신청상태 조회
        if (!postList.isEmpty()) {

            List<String> userIdList = postList.stream()
                    .map(BoardListItemVO::getUserId)
                    .distinct()
                    .toList();

            Map<String, String> applyStatusMap = authCloudUserRepository.findAllById(userIdList)
                    .stream()
                    .collect(Collectors.toMap(CloudUser::getUserId, CloudUser::getApplyStatus));

            //postList.forEach(post -> post.setApplyStatus(applyStatusMap.getOrDefault(post.getUserId(), "")));
            postList.forEach(post -> {
                String status = applyStatusMap.getOrDefault(post.getUserId(), "");
                post.setApplyStatus(status);
                try {
                    post.setApplyStatusNm(ApplyStatus.valueOf(status).getApplyStatusNm());
                } catch (IllegalArgumentException e) {
                    post.setApplyStatusNm("");
                }
            });

        }

        return BoardListResVO.builder()
                .postList(postList)
                .totalCount(totalCounts)
                .page(dto.getPage())
                .pageSize(dto.getPageSize())
                .build();

    }

    @Override
    @Transactional(value = "cmctTransactionManager")
    public BoardDetailResVO getDetailPost(Long postNo) {

        BoardDetailResVO vo = boardRepository.findDetailPost(postNo);
        if (vo == null) throw new BadRequestException("존재하지 않는 게시글입니다.");

        String applyStat = authCloudUserRepository.findByUserId(vo.getUserId())
                .orElseThrow(() -> new BadRequestException("작성자의 신청 상태를 불러올 수 없습니다."))
                .getApplyStatus();

        vo.setApplyStatus(applyStat);

        try {
            vo.setApplyStatusNm(ApplyStatus.valueOf(applyStat).getApplyStatusNm());
        } catch (IllegalArgumentException e) {
            vo.setApplyStatusNm("");
        }

        return vo;

    }


}
