package com.kjm.authgate.app.util.conn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionUtil {

    HttpServletRequest req;
    HttpSession session;

    public SessionUtil(HttpServletRequest req) {
        this.req = req;
    }

    public SessionUtil() {}

    public void setSession(boolean create) {
        session = req.getSession(create);

        if(!session.isNew()) {
            session.setMaxInactiveInterval(30*30);
        } else {
            session.setMaxInactiveInterval(30*30);
        }
    }

    public void invalidate() {
        session.invalidate();
    }


}
