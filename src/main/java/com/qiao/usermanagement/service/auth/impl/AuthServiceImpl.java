package com.qiao.usermanagement.service.auth.impl;

import com.qiao.usermanagement.dto.auth.LoginRequest;
import com.qiao.usermanagement.dto.auth.LoginResponse;
import com.qiao.usermanagement.security.JwtService;
import com.qiao.usermanagement.security.Role;
import com.qiao.usermanagement.service.auth.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager
            , JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.username(),
                                    request.password()
                            )
                    );

        } catch (Exception ex) {
            ex.printStackTrace();
            throw ex;
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        GrantedAuthority authority =
                userDetails
                        .getAuthorities()
                        .stream()
                        .findFirst()
                        .orElseThrow();

        String token = jwtService.generateToken(
                userDetails.getUsername(),
                Role.valueOf(authority.getAuthority())
        );

        return new LoginResponse(
                token, "Bearer"
        );

    }

}
