package com.kjm.authgate.frm.controller;

import com.kjm.authgate.app.util.CookieUtil;
import com.kjm.authgate.app.util.conn.ConnectionManager;
import com.kjm.authgate.frm.dto.FrmFnInfoDTO;
import com.kjm.authgate.frm.service.FrmFnService;
import com.kjm.authgate.frm.vo.FrmFnInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/frm")
public class FrmFnController {

    private static final Logger logger = LoggerFactory.getLogger(FrmFnController.class);

    private ConnectionManager conman;
    private FrmFnService frmFnService;

    public FrmFnController(ConnectionManager conman, FrmFnService frmFnService) {
        this.conman = conman;
        this.frmFnService = frmFnService;
    }

    @GetMapping("/functions")
    public ResponseEntity<HashMap<String, Object>> selectFnList(HttpServletRequest request) {

        HashMap<String, Object> result = new HashMap<>();

        List<FrmFnInfoVO> resultData = null;

        conman.getConnection("cmct"); // 이건 나중에 제거 대상 (중요)
        resultData = frmFnService.selectFnList();

        result.put("FnInfo", resultData);

        return ResponseEntity.ok(result);
    }


    @GetMapping("/functions/{fnNo}")
    public ResponseEntity<HashMap<String, Object>> selectGAInfo(HttpServletRequest request
                                                                , HttpServletResponse response
                                                                , @PathVariable Long fnNo
//                                                                , @RequestBody FrmFnInfoDTO frmFnInfoDTO
                                                                , HttpSession session

    ) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        //VO
        FrmFnInfoVO fnInfoVO = null;
        //DTO
        FrmFnInfoDTO frmInfoDTO = new FrmFnInfoDTO();

        //Number num = (Number) param.get("fnNo");

        frmInfoDTO.setFnNo( fnNo );
        //frmFnInfoDTO.setFnNm( (String) param.get("fnNm") );

        //CookieUtil
        CookieUtil cookieUtil = new CookieUtil(request, response);

        conman.getConnection("cmct"); // 이건 나중에 제거 대상 (중요)
        //Fn번호를 처음으로 쿠키를 세팅
        fnInfoVO = frmFnService.selectLoginFnService(frmInfoDTO, session, cookieUtil);
        result.put("ChosenFnInfo", fnInfoVO);

        return ResponseEntity.ok(result);
    }

    //
    @GetMapping("/loginInfo")
    public ResponseEntity<HashMap<String, Object>> loadLoginPage(
            HttpServletRequest request
            , HttpServletResponse response
            , HttpSession session
    ) {
        HashMap<String, Object> result = new HashMap<>();
        //VO
        FrmFnInfoVO resultData = null;
        //DTO
        FrmFnInfoDTO frmFnInfoDTO = new FrmFnInfoDTO();

        CookieUtil cookieUtil = new CookieUtil(request, response);

        String fnNo;

        fnNo = cookieUtil.getCookie("fnNo");

        frmFnInfoDTO.setFnNo( Long.valueOf(fnNo) );
        conman.getConnection("cmct");

        resultData = frmFnService.selectFnInfo(frmFnInfoDTO);

        session.setAttribute("FnInfo", resultData);
        result.put("DbInfo", resultData);

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/session")
    public ResponseEntity<HashMap<String, Object>> loadIntro(HttpServletRequest req
                          , HttpServletResponse res
                          , HttpSession session)
    {
        HashMap<String, Object> result = new HashMap<>();

        CookieUtil cookieUtil = new CookieUtil(req, res);
        cookieUtil.delCookie("fnNo");

        result.put("rc", 1);

        return ResponseEntity.ok(result);
    }


}