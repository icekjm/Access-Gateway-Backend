package com.kjm.authgate.frm.impl;

import com.kjm.authgate.app.util.CookieUtil;
import com.kjm.authgate.exception.*;
import com.kjm.authgate.frm.dto.FrmFnInfoDTO;
import com.kjm.authgate.frm.entity.FnInfo;
import com.kjm.authgate.frm.repository.CloudUserRepository;
import com.kjm.authgate.frm.repository.FnRepository;
import com.kjm.authgate.frm.service.FrmFnService;
import com.kjm.authgate.frm.vo.FrmFnInfoVO;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("FrmFnService")
public class FrmFnServiceImpl implements FrmFnService {

    Logger logger = LoggerFactory.getLogger(FrmFnServiceImpl.class);

    private final FnRepository fnRepository;
    private final CloudUserRepository cloudUserRepository;
    private final PasswordEncoder passwordEncoder;

    public FrmFnServiceImpl(FnRepository fnRepository, PasswordEncoder passwordEncoder, CloudUserRepository cloudUserRepository) {
        this.fnRepository = fnRepository;
        this.passwordEncoder = passwordEncoder;
        this.cloudUserRepository = cloudUserRepository;
    }

    @Override
    public List<FrmFnInfoVO> selectFnList() {

        List<FnInfo> fnList;

        try {
            fnList = fnRepository.findByUseYn("Y");
        } catch (DataAccessException e) {
            throw new InternalServerException("기능 목록 조회 중 오류가 발생했습니다");
        }

        return fnList.stream()
                .map(fn -> new FrmFnInfoVO.FnVOBuilder()
                        .setFnNo(fn.getFnNo())
                        .setFnNm(fn.getFnNm())
                        .build())
                .collect(Collectors.toList());

    }

    @Override
    public FrmFnInfoVO selectLoginFnService(
            FrmFnInfoDTO frmInfoDTO
            ,   HttpSession session
            ,   CookieUtil cookieUtil
    ) {

        FrmFnInfoVO fnInfoVO = null;
        boolean serviceYn;
        //서비스 여부 조회
        serviceYn = fnRepository.existsByFnNoAndFnNmAndServiceYn(frmInfoDTO.getFnNo(), frmInfoDTO.getFnNm(), "Y");

        if(serviceYn) {
            FnInfo fnInfo = fnRepository.findByFnNoAndFnNmAndServiceYn(frmInfoDTO.getFnNo(), frmInfoDTO.getFnNm(), "Y");

            fnInfoVO = new FrmFnInfoVO.FnVOBuilder()
                    .setFnNo(fnInfo.getFnNo())
                    .setFnNm(fnInfo.getFnNm())
                    .setServiceYn(fnInfo.getServiceYn())
                    .setFnImgNm(fnInfo.getFnImgNm())
                    .setLogoNm(fnInfo.getLogoNm())
                    .build();

            if (fnInfoVO != null) {
                session.setAttribute("fnInfo", fnInfoVO);
                cookieUtil.setCookie("fnNo", String.valueOf(fnInfoVO.getFnNo()));

            }
        } else {
            throw new NotFoundException("현재 서비스중인 기능이 아닙니다");
        }


        return fnInfoVO;
    }

    @Override
    public FrmFnInfoVO selectFnInfo(
            FrmFnInfoDTO frmInfoDTO
    ) {

        FrmFnInfoVO fnInfoVO = null;
        FnInfo fnInfo = null;

        try {
            fnInfo = fnRepository.findByFnNo(frmInfoDTO.getFnNo());
        } catch (DataAccessException e) {
            throw new InternalServerException("해당 기능정보 불러오는 중 오류가 발생했습니다");
        }

        return new FrmFnInfoVO.FnVOBuilder()
                .setFnNo(fnInfo.getFnNo())
                .setFnNm(fnInfo.getFnNm())
                .setServiceYn(fnInfo.getServiceYn())
                .setFnImgNm(fnInfo.getFnImgNm())
                .setLogoNm(fnInfo.getLogoNm())
                .build();

    }


}
