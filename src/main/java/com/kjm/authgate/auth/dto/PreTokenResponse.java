package com.kjm.authgate.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PreTokenResponse {
    boolean mfaRequired;
    String preAuthToken;
    String tokenType;
}
