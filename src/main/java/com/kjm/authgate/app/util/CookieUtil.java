package com.kjm.authgate.app.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CookieUtil {

    HttpServletRequest request;
    HttpServletResponse response;

    public CookieUtil(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    public String getCookieKey() {

        String mathKey = "";
        String mathString = "";

        StringBuffer sb = new StringBuffer();

        while(sb.length() < 5) {
            sb.append((char)(Math.random() * 26 + 65));
        }
        mathKey = sb.toString();

        Calendar cal = Calendar.getInstance();
        Date dateToday = cal.getTime();
        String today = new SimpleDateFormat("yyyyMMddHHmmss").format(dateToday);

        mathString = mathKey + today;
        return mathString;
    }

    //cookie setting
    public void setCookie(String para, String cookieVal) {

        if("fnNo".equals(para)) {
            Cookie fnNoCookie = new Cookie("fnNo", cookieVal );
            fnNoCookie.setPath("/");
            fnNoCookie.setMaxAge(2592000);
            response.addCookie(fnNoCookie);
        }
    }

    public String getCookie(String para) {

        String retCookie = "";
        String strFnNo = "";

        Cookie[] cookies = request.getCookies();

        if(cookies != null) {
            for (Cookie cookie : cookies) {
                if("fnNo".equals(cookie.getName())) {
                    strFnNo = cookie.getValue();
                }
            }
            if("fnNo".equals(para)) {
                retCookie = strFnNo;
            }
        }
        return retCookie;
    }
    
    //쿠키삭제
    public void delCookie(String para) {
        Cookie[] cookies = request.getCookies();
        for (Cookie cookie : cookies) {
            if(para.equals(cookie.getName())) {
                cookie.setPath("/");
                cookie.setMaxAge(0);
                response.addCookie(cookie);
            }
        }
    }

}
