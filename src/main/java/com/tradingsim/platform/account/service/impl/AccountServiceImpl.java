package com.tradingsim.platform.account.service.impl;

import com.tradingsim.platform.account.dto.AddFundsRequest;
import com.tradingsim.platform.account.dto.UpdateProfileRequest;
import com.tradingsim.platform.account.dto.UserProfileResponse;
import com.tradingsim.platform.account.entity.UserProfile;
import com.tradingsim.platform.account.repository.UserProfileRepository;
import com.tradingsim.platform.account.service.AccountService;
import com.tradingsim.platform.auth.entity.User;
import com.tradingsim.platform.auth.repository.UserRepository;
import com.tradingsim.platform.common.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;

@Service
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public AccountServiceImpl(UserRepository userRepository, UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(Long userId) {
        UserProfile profile = getProfileByUserId(userId);
        return toResponse(profile);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(Long userId, UpdateProfileRequest request) {
        UserProfile profile = getProfileByUserId(userId);
        profile.setFullName(request.fullName());
        profile.setPhone(request.phone());
        profile.setPan(request.pan());
        profile.setAadhaar(request.aadhaar());
        profile = userProfileRepository.save(profile);
        return toResponse(profile);
    }

    @Override
    @Transactional
    public UserProfileResponse addFunds(Long userId, AddFundsRequest request) {
        UserProfile profile = getProfileByUserId(userId);
        profile.setVirtualBalance(profile.getVirtualBalance().add(request.amount()).setScale(4, RoundingMode.HALF_UP));
        profile = userProfileRepository.save(profile);
        return toResponse(profile);
    }

    private UserProfile getProfileByUserId(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ApiException("User not found"));
                    UserProfile profile = new UserProfile();
                    profile.setUser(user);
                    return userProfileRepository.save(profile);
                });
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getUser().getId(),
                profile.getUser().getEmail(),
                profile.getFullName(),
                profile.getPhone(),
                profile.getPan(),
                profile.getAadhaar(),
                profile.getVirtualBalance()
        );
    }
}
