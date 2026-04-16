package com.Shopitry.ShopitryApp.service;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Shopitry.ShopitryApp.SeriveInt.AuthService;
import com.Shopitry.ShopitryApp.dto.AuthResponse;
import com.Shopitry.ShopitryApp.dto.LoginRequest;
import com.Shopitry.ShopitryApp.dto.RegisterRequest;
import com.Shopitry.ShopitryApp.exception.DuplicateResourceException;
import com.Shopitry.ShopitryApp.repository.UserRepository;
import com.Shopitry.ShopitryApp.security.JwtUtil;
import com.Shopitry.ShopitryApp.entity.User;

@Service
public class AuthSerivceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    public AuthSerivceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil,
                           UserDetailsServiceImpl userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                User.Role.ROLE_USER
        );
        userRepository.save(user);

        UserPrincipal userPrincipal = UserPrincipal.build(user);
        String token = jwtUtil.generateToken(userPrincipal);

        return new AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userPrincipal);

        return new AuthResponse(token, userPrincipal.getUsername(),
                userPrincipal.getAuthorities().iterator().next().getAuthority(),
                userPrincipal.getId());
    }
}