package com.adrianalexandru.payment_gateway.idempotency;

public sealed interface IdempotencyResult {
	record Proceed(IdempotencyKey idempotencyKey) implements IdempotencyResult {
	}
	
	record Replay(int responseCode, String responseBody) implements IdempotencyResult {
	}
	
	record Mismatch() implements IdempotencyResult {
	}
	
	record InProgress() implements IdempotencyResult {
	}
}
