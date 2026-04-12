package com.kjm.authgate.frm.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
public class FrmJoinUserResVO {

    private final String userId;
    private final String createdAt;

    @Builder
    public FrmJoinUserResVO(String userId, String createdAt) {
        this.userId = userId;
        this.createdAt = createdAt;
    }

}
