package com.softwhere.authseversartt.controllers;

import com.softwhere.authseversartt.properties.JwkProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwkProperties.App app;
    private final JwtEncoder jwtEncoder;
    private final long expiresIn = 3600L;



    @PostMapping("/public/login")
    public ResponseEntity<Map> login(@RequestBody Map<String,String> body){
        String username = body.get("username");
        String password = body.get("password");
        UsernamePasswordAuthenticationToken authReq = new UsernamePasswordAuthenticationToken(username, password);
        try{
            Authentication auth = authenticationManager.authenticate(authReq);
            UserDetails user = (UserDetails) auth.getPrincipal();
            Instant now = Instant.now();
            JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(app.issuer())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .subject(user.getUsername())
                .claim("scope", "openid profile")
                .build();
            String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
            return ResponseEntity.ok(Map.of("access_token", token, "token_type", "Bearer", "expires_in", expiresIn));
        }catch (AuthenticationException ex){
            return ResponseEntity.status(401).body(Map.of("error","invalid_grant"));
        }
    }
}
