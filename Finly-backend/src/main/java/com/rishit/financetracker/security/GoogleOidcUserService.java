package com.rishit.financetracker.security;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class GoogleOidcUserService extends OidcUserService {

    @Override
    public OidcUser loadUser(
            org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest userRequest
    ) throws OAuth2AuthenticationException {
        OidcUser user = super.loadUser(userRequest);
        String email = user.getAttribute("email");
        Boolean emailVerified = user.getAttribute("email_verified");
        if (email == null || !Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "Google did not provide a verified email address"
            );
        }
        return user;
    }
}
