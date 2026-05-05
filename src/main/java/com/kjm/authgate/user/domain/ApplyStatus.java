package com.kjm.authgate.user.domain;

import lombok.Getter;

@Getter
public enum ApplyStatus {
    //enum상수(WAITING, APPROVED, REJECTED)
    WAITING("신청 대기중"),
    APPROVED("승인완료"),
    REJECTED("반려됨");

    private final String applyStatusNm;

    ApplyStatus(String applyStatusNm) {
        this.applyStatusNm = applyStatusNm;
    }


}
