package com.tradingsim.platform.account.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 120) String fullName,
        @Pattern(regexp = "^[0-9+() -]{7,20}$", message = "Invalid phone") String phone,
        @Size(max = 20) String pan,
        @Size(max = 20) String aadhaar
) {
}
