package com.tradingsim.platform.account.controller;

import com.tradingsim.platform.account.dto.AddFundsRequest;
import com.tradingsim.platform.account.dto.UpdateProfileRequest;
import com.tradingsim.platform.account.dto.UserProfileResponse;
import com.tradingsim.platform.account.service.AccountService;
import com.tradingsim.platform.common.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    public UserProfileResponse getMyProfile() {
        return accountService.getMyProfile(SecurityUtils.currentUserId());
    }

    @PutMapping("/me")
    public UserProfileResponse updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return accountService.updateMyProfile(SecurityUtils.currentUserId(), request);
    }

    @PostMapping("/add-funds")
    public UserProfileResponse addFunds(@Valid @RequestBody AddFundsRequest request) {
        return accountService.addFunds(SecurityUtils.currentUserId(), request);
    }
}
