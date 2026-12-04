package com.adrianalexandru.payment_gateway.idempotency;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequestHasherTests {
	
	@Test
	void matchesKnownSha256Value() {
		assertThat(RequestHasher.sha256("abc"))
				.isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
	}
	
	void differentInputsGiveDifferentHashes() {
		assertThat(RequestHasher.sha256("abc")).isNotEqualTo(RequestHasher.sha256("def"));
	}
}
