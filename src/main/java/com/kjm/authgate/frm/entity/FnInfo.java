package com.kjm.authgate.frm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_fn_info", schema = "cmct")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FnInfo {

    @Id
    @Column(name = "fn_no")
    private Long fnNo;

    @Column(name = "fn_nm")
    private String fnNm;

    @Column(name = "use_yn")
    private String useYn;

    @Column(name = "service_yn")
    private String serviceYn;

    @Column(name = "fn_img_nm")
    private String fnImgNm;

    @Column(name = "logo_nm")
    private String logoNm;

}
