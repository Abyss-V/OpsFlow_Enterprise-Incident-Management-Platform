package com.opsflow.backend.auth;

import com.opsflow.backend.exception.LoginException;
import com.opsflow.backend.exception.SignupException;
import com.opsflow.backend.user.UserAccount;
import com.opsflow.backend.user.UserAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import com.opsflow.backend.user.UserRole;

import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthenticationService {
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    public AuthenticationService(UserAccountRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public String login(LoginRequest loginRequest)
    {
        Authentication authentication =  authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),loginRequest.getPassword()));
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        userRepository.findByEmail(userPrincipal.getUsername()).orElseThrow(()->new LoginException("Login Error"));
        Instant now = Instant.now();
        long expiry = 900L;
        String scope = authentication.getAuthorities().stream().
                map(GrantedAuthority::getAuthority).
                collect(Collectors.joining(" "));
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("self").issuedAt(now).expiresAt(now.plusSeconds(expiry))
                .subject(authentication.getName()).claim("scope",scope).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
    @Transactional
    public UserAccount signup(SignupRequest signupRequest)
    {
        String email = signupRequest.getEmail();
        Optional<UserAccount> existingUser =  userRepository.findByEmail(email);
        if(existingUser.isPresent())
        {
            throw new SignupException("this Email already has account");
        }
        String hashedPassword = passwordEncoder.encode(signupRequest.getPassword());
        UserAccount user = new UserAccount();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(hashedPassword);
        user.setRole(UserRole.VISITOR);
        user.setVerified(false);
        return userRepository.save(user);
    }
}
