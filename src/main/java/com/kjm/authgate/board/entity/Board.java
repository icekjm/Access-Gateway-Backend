package com.kjm.authgate.board.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_board_post", schema = "cmct")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SequenceGenerator(
        name = "board_post_seq_gen",
        sequenceName = "tb_board_post_seq", // DB 시퀀스 이름
        allocationSize = 1                  // 1씩증가
)
@Getter
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "board_post_seq_gen")
    @Column(name = "post_no")
    private Long postNo;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "fn_no")
    private Long fnNo;

    @Column(name = "title")
    private String title;

    @Column(name = "content")
    private String content;

    @CreatedDate
    @Column(name = "reg_dt", updatable = false)
    private LocalDateTime regDt;

    @LastModifiedDate
    @Column(name = "chg_dt")
    private LocalDateTime chgDt;

    @Builder
    public Board(
        Long postNo,
        String userId,
        Long fnNo,
        String title,
        String content,
        LocalDateTime regDt,
        LocalDateTime chgDt
    ) {
        this.postNo = postNo;
        this.userId = userId;
        this.fnNo = fnNo;
        this.title = title;
        this.content = content;
        this.regDt = regDt;
        this.chgDt = chgDt;
    }

}
