package com.tradingsim.platform.account.service;

import com.tradingsim.platform.account.dto.AddFundsRequest;
import com.tradingsim.platform.account.dto.UpdateProfileRequest;
import com.tradingsim.platform.account.dto.UserProfileResponse;

public interface AccountService {
    UserProfileResponse getMyProfile(Long userId);
    UserProfileResponse updateMyProfile(Long userId, UpdateProfileRequest request);
    UserProfileResponse addFunds(Long userId, AddFundsRequest request);
}
