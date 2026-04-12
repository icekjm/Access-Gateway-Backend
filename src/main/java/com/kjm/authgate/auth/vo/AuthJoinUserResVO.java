package com.kjm.authgate.auth.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AuthJoinUserResVO {

    private final String userId;
    private final String createdAt;

    @Builder
    public AuthJoinUserResVO(String userId, String createdAt) {
        this.userId = userId;
        this.createdAt = createdAt;
    }

}
