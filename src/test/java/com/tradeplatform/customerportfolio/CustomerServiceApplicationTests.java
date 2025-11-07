package com.tradeplatform.customerportfolio;

import com.tradeplatform.customerportfolio.domain.Ticker;
import com.tradeplatform.customerportfolio.domain.TradeAction;
import com.tradeplatform.customerportfolio.dto.StockTradeRequest;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class CustomerServiceApplicationTests {

	private static final Logger log= LoggerFactory.getLogger(CustomerServiceApplicationTests.class);

	@Autowired
	private WebTestClient client;

	@Test
	public void customerInformationTest(){
		getCustomer(1, HttpStatus.OK)
				.jsonPath("$.name").isEqualTo("Sam")
				.jsonPath("$.balance").isEqualTo(10000)
				.jsonPath("$.holdings").isEmpty();
	}

	@Test
	public void butAndSell(){
		StockTradeRequest request1 = new StockTradeRequest(Ticker.GOOGLE, 100, 5, TradeAction.BUY);
		trade(2, request1, HttpStatus.OK)
				.jsonPath("$.balance").isEqualTo(9500)
				.jsonPath("$.totalPrice").isEqualTo(500);

		StockTradeRequest request2 = new StockTradeRequest(Ticker.GOOGLE, 100, 10, TradeAction.BUY);
		trade(2, request2, HttpStatus.OK)
				.jsonPath("$.balance").isEqualTo(8500)
				.jsonPath("$.totalPrice").isEqualTo(1000);

		getCustomer(2,HttpStatus.OK)
				.jsonPath("$.balance").isEqualTo(8500)
				.jsonPath("$.holdings[0].ticker").isEqualTo("GOOGLE")
				.jsonPath("$.holdings[0].quantity").isEqualTo(15);

		//sell some shares
		StockTradeRequest sellRequest1 = new StockTradeRequest(Ticker.GOOGLE, 110, 5, TradeAction.SELL);
		trade(2, sellRequest1, HttpStatus.OK)
				.jsonPath("$.balance").isEqualTo(9050)
				.jsonPath("$.totalPrice").isEqualTo(550);

		StockTradeRequest sellRequest2 = new StockTradeRequest(Ticker.GOOGLE, 110, 10, TradeAction.SELL);
		trade(2, sellRequest2, HttpStatus.OK)
				.jsonPath("$.balance").isEqualTo(10150)
				.jsonPath("$.totalPrice").isEqualTo(1100);

		getCustomer(2,HttpStatus.OK)
				.jsonPath("$.holdings").isNotEmpty()
				.jsonPath("$.holdings[0].ticker").isEqualTo("GOOGLE")
				.jsonPath("$.holdings[0].quantity").isEqualTo(0);

	}

	@Test
	public void customerNotFoundTest(){
		getCustomer(99, HttpStatus.NOT_FOUND)
				.jsonPath("$.detail").isEqualTo("Customer [id=99] is not found.");

		StockTradeRequest sellRequest2 = new StockTradeRequest(Ticker.GOOGLE, 110, 10, TradeAction.SELL);
		trade(10, sellRequest2, HttpStatus.NOT_FOUND)
				.jsonPath("$.detail").isEqualTo("Customer [id=10] is not found.");

	}

	@Test
	public void insufficientBalanceTest(){
		StockTradeRequest request = new StockTradeRequest(Ticker.AMAZON, 2000, 10, TradeAction.BUY);
		trade(3, request, HttpStatus.BAD_REQUEST)
				.jsonPath("$.detail").isEqualTo("Customer [id=3] has insufficient balance for the trade.");
	}

	@Test
	public void insufficientSharesTest(){
		StockTradeRequest request = new StockTradeRequest(Ticker.MICROSOFT, 150, 5, TradeAction.SELL);
		trade(3, request, HttpStatus.BAD_REQUEST)
				.jsonPath("$.detail").isEqualTo("Customer [id=3] has insufficient shares for the trade.");
	}


	private WebTestClient.BodyContentSpec getCustomer(Integer id, HttpStatus expectedStatus){
		return this.client.get()
				.uri("/customers/{id}", id)
				.exchange()
				.expectStatus().isEqualTo(expectedStatus)
				.expectBody()
				.consumeWith(res->log.info("response {}", new String(res.getResponseBody())));

	}

	private WebTestClient.BodyContentSpec trade(Integer id, StockTradeRequest request, HttpStatus expectedStatus){
		return this.client.post()
				.uri("/customers/{id}/trade", id)
				.bodyValue(request)
				.exchange()
				.expectStatus().isEqualTo(expectedStatus)
				.expectBody()
				.consumeWith(res->log.info("response {}", new String(res.getResponseBody())));

	}
}
