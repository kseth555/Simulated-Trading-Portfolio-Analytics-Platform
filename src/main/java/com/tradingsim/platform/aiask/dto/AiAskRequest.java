package com.tradingsim.platform.aiask.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AiAskRequest(
        @NotBlank String question,
        @NotNull Long portfolioId,
        @NotBlank String symbol
) {
}
