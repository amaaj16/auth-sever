package com.softwhere.authseversartt;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/secure")
public class CustomUserInfoController {

    @GetMapping("/userinfo")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null) { // si no pasó por el filtro, 401
            throw new org.springframework.security.access.AccessDeniedException("Unauthenticated");
        }
        return Map.of(
                "sub", jwt.getSubject(),
                "claims", jwt.getClaims()
        );
    }
}
