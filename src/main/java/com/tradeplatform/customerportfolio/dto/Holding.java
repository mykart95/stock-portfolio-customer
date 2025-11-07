package com.tradeplatform.customerportfolio.dto;

import com.tradeplatform.customerportfolio.domain.Ticker;

public record Holding(Ticker ticker, Integer quantity) {
}
