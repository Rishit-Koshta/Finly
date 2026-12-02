package com.rishit.financetracker.security;

import com.rishit.financetracker.dto.LoginResponseDTO;
import com.rishit.financetracker.services.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            UserService userService,
            @Value("${finly.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        this.userService = userService;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            throw new ServletException("Google sign-in did not return an OpenID Connect user");
        }

        LoginResponseDTO tokens = userService.loginWithGoogle(
                oidcUser.getAttribute("email"),
                oidcUser.getAttribute("name")
        );
        String callback = frontendUrl + "/oauth/callback#accessToken="
                + encode(tokens.getAccessToken())
                + "&refreshToken=" + encode(tokens.getRefreshToken())
                + "&userId=" + encode(tokens.getUserId());
        response.sendRedirect(callback);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
