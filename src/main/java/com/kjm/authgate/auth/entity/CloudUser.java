package com.kjm.authgate.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_cloud_user_info")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CloudUser {

    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "user_pw")
    private String userPw;

    @Column(name = "user_nm")
    private String userNm;

    @Column(name = "phone_no")
    private String phoneNo;

    @Column(name = "email")
    private String email;

    @Column(name = "role")
    private String role;

    @Column(name = "apply_status")
    private String applyStatus;

    @CreatedDate
    @Column(name = "reg_dt", updatable = false)
    private LocalDateTime regDt;

    @LastModifiedDate
    @Column(name = "chg_dt")
    private LocalDateTime chgDt;

    @Builder
    public CloudUser(
            String userId,
            String userPw,
            String userNm,
            String phoneNo,
            String email,
            String role,
            String applyStatus
    ) {
        this.userId = userId;
        this.userPw = userPw;
        this.userNm = userNm;
        this.phoneNo = phoneNo;
        this.email = email;
        this.role = role;
        this.applyStatus = applyStatus;
    }
}
