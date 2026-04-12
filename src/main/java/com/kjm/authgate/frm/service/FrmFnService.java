package com.kjm.authgate.frm.service;

import com.kjm.authgate.app.util.CookieUtil;
import com.kjm.authgate.frm.dto.FrmFnInfoDTO;
import com.kjm.authgate.frm.vo.FrmFnInfoVO;
import jakarta.servlet.http.HttpSession;

import java.util.List;

public interface FrmFnService {
    List<FrmFnInfoVO> selectFnList ();
    FrmFnInfoVO selectLoginFnService (FrmFnInfoDTO frmInfoDTO
            , HttpSession session
            , CookieUtil cookieUtil);
    FrmFnInfoVO selectFnInfo(FrmFnInfoDTO frmInfoDTO);
//    FrmJoinUserResVO joinAccessCloud(FrmJoinUserReqDTO frmJoinUserReqDTO);

}
