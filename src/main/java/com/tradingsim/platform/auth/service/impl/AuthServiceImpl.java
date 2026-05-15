package com.tradingsim.platform.auth.service.impl;

import com.tradingsim.platform.auth.dto.AuthResponse;
import com.tradingsim.platform.auth.dto.LoginRequest;
import com.tradingsim.platform.auth.dto.SignupRequest;
import com.tradingsim.platform.auth.entity.User;
import com.tradingsim.platform.auth.repository.UserRepository;
import com.tradingsim.platform.account.entity.UserProfile;
import com.tradingsim.platform.account.repository.UserProfileRepository;
import com.tradingsim.platform.auth.security.JwtService;
import com.tradingsim.platform.auth.service.AuthService;
import com.tradingsim.platform.common.exception.ApiException;
import com.tradingsim.platform.portfolio.entity.Portfolio;
import com.tradingsim.platform.portfolio.repository.PortfolioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PortfolioRepository portfolioRepository,
                           UserProfileRepository userProfileRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException("Email already exists");
        }

        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user = userRepository.save(user);

        Portfolio portfolio = new Portfolio();
        portfolio.setUser(user);
        portfolio.setName("Default Portfolio");
        portfolioRepository.save(portfolio);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        userProfileRepository.save(profile);

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getId());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ApiException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getId());
    }
}
