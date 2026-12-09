package com.adrianalexandru.payment_gateway.bank;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record BankAuthorizationResponse(
		long amount,
		@JsonProperty("authorization_id") String authorizationId,
		@JsonProperty("created_at") Instant createdAt,
		String currency,
		@JsonProperty("expires_at") Instant expiresAt,
		String status
) {
}
