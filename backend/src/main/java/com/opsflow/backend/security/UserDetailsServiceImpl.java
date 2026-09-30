package com.opsflow.backend.security;

import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserAccountRepository userRepository;


    public UserDetailsServiceImpl(UserAccountRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String email)
    {
        UserAccount user = userRepository.findByEmail(email).orElseThrow(RuntimeException::new);
        return User.builder().username(user.getEmail()).password(user.getPassword()).roles(user.getRole().name()).build();
    }
}
