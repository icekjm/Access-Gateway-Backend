package com.kjm.authgate.frm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "tb_cloud_user_info")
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
