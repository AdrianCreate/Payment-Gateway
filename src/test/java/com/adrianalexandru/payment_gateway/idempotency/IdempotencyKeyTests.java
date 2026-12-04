package com.adrianalexandru.payment_gateway.idempotency;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdempotencyKeyTests {
	private IdempotencyKey idempotencyKey = new IdempotencyKey("test-key", "/test-path", "hash-1");
	
	@Test
	void idempotencyKeyIsInProgress() {
		assertThat(idempotencyKey.isInProgress()).isTrue();
	}
	
	@Test
	void idempotencyKeyIsCompleted() {
		UUID paymentId = UUID.randomUUID();
		idempotencyKey.complete(paymentId, 200, "test-response");
		assertThat(idempotencyKey.isInProgress()).isFalse();
		assertThat(idempotencyKey.getPaymentId()).isEqualTo(paymentId);
		assertThat(idempotencyKey.getResponseCode()).isEqualTo(200);
		assertThat(idempotencyKey.getResponseBody()).isEqualTo("test-response");
	}
	
	@Test
	void completingTwiceThrowsAndKeepsOriginalResponse() {
		idempotencyKey.complete(UUID.randomUUID(), 200, "first-response");
		assertThatThrownBy(() -> idempotencyKey.complete(UUID.randomUUID(), 500, "second-response"))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("completed");
		assertThat(idempotencyKey.getResponseBody()).isEqualTo("first-response");
		assertThat(idempotencyKey.getResponseCode()).isEqualTo(200);
	}
	
	@Test
	void matchesRequestHash() {
		assertThat(idempotencyKey.matches("hash-1")).isTrue();
		assertThat(idempotencyKey.matches("hash-2")).isFalse();
	}
	
}
