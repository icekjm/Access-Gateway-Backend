package com.kjm.authgate.board.repository;

import com.kjm.authgate.board.dto.BoardSearchReqDTO;
import com.kjm.authgate.board.entity.QBoard;
import com.kjm.authgate.board.vo.BoardDetailResVO;
import com.kjm.authgate.board.vo.BoardListItemVO;
import com.kjm.authgate.frm.entity.QFnInfo;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class BoardRepositoryImpl implements BoardRepositoryCustom {

    @PersistenceContext(unitName = "cmct")
    private EntityManager entityManager;

    private JPAQueryFactory queryFactory;

    @PostConstruct
    public void init() {
        queryFactory = new JPAQueryFactory(entityManager);
    }

    private final QBoard board = QBoard.board;
    private final QFnInfo fnInfo = QFnInfo.fnInfo;

    @Override
    public List<BoardListItemVO> searchPosts(BoardSearchReqDTO dto) {
        return queryFactory.select(Projections.fields(
                        BoardListItemVO.class,
                        board.postNo,
                        board.userId,
                        board.fnInfo.fnNo,
                        fnInfo.fnNm,
                        board.title,
                        board.content,
                        board.regDt
                ))
                .from(board)
                .join(board.fnInfo, fnInfo)
                .where(searchCondition(dto.getSearchType(), dto.getSearchValue()))
                .orderBy(board.postNo.desc())
                .offset((long) (dto.getPage() - 1) * dto.getPageSize())
                .limit(dto.getPageSize())
                .fetch();

    }

    @Override
    public long countPosts(BoardSearchReqDTO dto) {
        Long count = queryFactory
                .select(board.count())
                .from(board)
                .join(board.fnInfo, fnInfo)
                .where(searchCondition(dto.getSearchType(), dto.getSearchValue()))
                .fetchOne();

        return count != null ? count : 0L;

    }

    @Override
    public BoardDetailResVO findDetailPost(Long postNo) {
        return queryFactory.select(Projections.fields(
                        BoardDetailResVO.class,
                        board.postNo,
                        board.fnInfo.fnNm,
                        board.title,
                        board.content,
                        board.userId,
                        board.regDt
                ))
                .from(board)
                .join(board.fnInfo, fnInfo)
                .where(board.postNo.eq(postNo))
                .fetchOne();

    }

    private BooleanExpression searchCondition(String searchType, String searchValue) {

        if (!StringUtils.hasText(searchValue) || !StringUtils.hasText(searchType)) {
            return null;
        }

        return switch (searchType) {
            case "title" -> board.title.containsIgnoreCase(searchValue);
            case "content" -> board.content.containsIgnoreCase(searchValue);
            case "writer" -> board.userId.containsIgnoreCase(searchValue);
            default -> null;
        };
    }

}
