package com.tradeplatform.customerportfolio.dto;

import com.tradeplatform.customerportfolio.domain.Ticker;
import com.tradeplatform.customerportfolio.domain.TradeAction;

public record StockTradeRequest(Ticker ticker,
                                Integer price,
                                Integer quantity,
                                TradeAction action) {

    public Integer totalAmount(){
        return price * quantity;
    }
}
