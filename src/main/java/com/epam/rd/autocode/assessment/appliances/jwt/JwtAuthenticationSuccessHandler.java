package com.epam.rd.autocode.assessment.appliances.jwt;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    @Value("${jwt.expiration}")
    private long expirationMs;

    private final JwtUtil jwtUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String email = authentication.getName();
        String token = jwtUtil.generateToken(email);

        String cookie = "JWT_TOKEN=" + token
                + "; Path=/"
                + "; HttpOnly"
                + "; Max-Age=" + (expirationMs / 1000)
                + (request.isSecure() ? "; Secure" : "")
                + "; SameSite=Strict";

        response.addHeader("Set-Cookie", cookie);
        getRedirectStrategy().sendRedirect(request, response, "/");
    }
}