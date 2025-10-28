package com.softwhere.authseversartt.services;

import com.softwhere.authseversartt.repsitories.UserRepository;
import com.softwhere.authseversartt.utils.converters.UserConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OidcUserInfoService {

    private final UserRepository userRepository;

    public OidcUserInfo loadUser(String username) {
        return UserConverter.createUser(userRepository.findByUsername(username));
    }





}
