package com.adrianalexandru.payment_gateway.bank;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankAuthorizationRequest(
		@JsonProperty("card_number") String cardNumber,
		@JsonProperty("expiry_month") int expiryMonth,
		@JsonProperty("expiry_year") int expiryYear,
		String cvv,
		long amount) {
	
	@Override
	public String toString() {
		String last4 = cardNumber != null && cardNumber.length() >= 4
				? cardNumber.substring(cardNumber.length() - 4)
				: "????";
		return String.format("BankAuthorizationRequest[card=****%s, amount=%d, expiry=%02d/%d]",
				last4, amount, expiryMonth, expiryYear);
	}
}
