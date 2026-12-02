package com.rishit.financetracker.configs;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

public class GoogleOAuthConfiguredCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return StringUtils.hasText(context.getEnvironment().getProperty(
                "spring.security.oauth2.client.registration.google.client-id"))
                && StringUtils.hasText(context.getEnvironment().getProperty(
                "spring.security.oauth2.client.registration.google.client-secret"));
    }
}
