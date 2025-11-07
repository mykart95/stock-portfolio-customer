package com.tradeplatform.customerportfolio.dto;

import com.tradeplatform.customerportfolio.domain.Ticker;
import com.tradeplatform.customerportfolio.domain.TradeAction;

public record StockTradeResponse(Integer customerId,
                                 Ticker ticker,
                                 Integer price,
                                 Integer quantity,
                                 TradeAction action,
                                 Integer totalPrice,
                                 Integer balance) {

}
