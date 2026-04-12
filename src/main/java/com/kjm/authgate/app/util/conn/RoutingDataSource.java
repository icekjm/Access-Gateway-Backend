package com.kjm.authgate.app.util.conn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

 

public class RoutingDataSource extends AbstractRoutingDataSource{

    @Override
    protected Object determineCurrentLookupKey() {
    	
    	HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    	HttpSession session = request.getSession();
    	String dbNm = String.valueOf(session.getAttribute("DB_NM"));
    	
    	if(!"".equals(dbNm) && !"null".equals(dbNm)) {
    		return dbNm.toLowerCase();
    	} else {
            return "cmct";
    	}
    }
}