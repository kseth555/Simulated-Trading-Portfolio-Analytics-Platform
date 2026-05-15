package com.tradingsim.platform.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AddFundsRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount
) {
}
