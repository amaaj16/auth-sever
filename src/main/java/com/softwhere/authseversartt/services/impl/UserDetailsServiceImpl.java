package com.softwhere.authseversartt.services.impl;

import com.softwhere.authseversartt.documents.UserDoc;
import com.softwhere.authseversartt.repsitories.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repo;

    public UserDetailsServiceImpl(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserDoc u = repo.findByUsername(username);
        if (u == null) throw new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found");
        return User.withUsername(u.getUsername()).password(u.getPswMd5()).build();
    }
}
