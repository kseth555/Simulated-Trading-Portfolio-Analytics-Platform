package com.tradingsim.platform.marketdata.dto;

import java.math.BigDecimal;

public record PricePointResponse(
        int index,
        BigDecimal close
) {
}
