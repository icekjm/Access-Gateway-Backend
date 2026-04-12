package com.kjm.authgate.frm.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public class FrmFnInfoVO {
    private final Long fnNo;
    private final String fnNm;
    private final String serviceYn;
    private final String fnImgNm;
    private final String logoNm;

    public FrmFnInfoVO(FnVOBuilder builder) {
        this.fnNo = builder.fnNo;
        this.fnNm = builder.fnNm;
        this.serviceYn = builder.serviceYn;
        this.fnImgNm = builder.fnImgNm;
        this.logoNm = builder.logoNm;
    }

    public static class FnVOBuilder{
        private Long fnNo;
        private String fnNm;
        private String serviceYn;
        private String fnImgNm;
        private String logoNm;

        public FnVOBuilder setFnNo(Long fnNo){
            this.fnNo = fnNo;
            return this;
        }

        public FnVOBuilder setFnNm(String fnNm) {
            this.fnNm = fnNm;
            return this;
        }

        public FnVOBuilder setServiceYn(String serviceYn){
            this.serviceYn = serviceYn;
            return this;
        }

        public FnVOBuilder setFnImgNm(String fnImgNm) {
            this.fnImgNm = fnImgNm;
            return this;
        }

        public FnVOBuilder setLogoNm(String logoNm) {
            this.logoNm = logoNm;
            return this;
        }

        public FrmFnInfoVO build() {
            return new FrmFnInfoVO(this);
        }

    }


}
