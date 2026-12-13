package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

final class FormToken {
    private static final String ATTRIBUTE = "formToken";

    private FormToken() {
    }

    static String forSession(HttpServletRequest request) {
        var session = request.getSession();
        synchronized (session) {
            if (session.getAttribute(ATTRIBUTE) instanceof String token) {
                return token;
            }
            String token = UUID.randomUUID().toString();
            session.setAttribute(ATTRIBUTE, token);
            return token;
        }
    }

    static boolean matches(HttpServletRequest request) {
        var session = request.getSession(false);
        String token = request.getParameter("token");
        return session != null && token != null && token.equals(session.getAttribute(ATTRIBUTE));
    }
}
