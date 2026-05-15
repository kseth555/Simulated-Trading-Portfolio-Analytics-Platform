package com.tradingsim.platform.account.dto;

import java.math.BigDecimal;

public record UserProfileResponse(
        Long userId,
        String email,
        String fullName,
        String phone,
        String pan,
        String aadhaar,
        BigDecimal virtualBalance
) {
}
