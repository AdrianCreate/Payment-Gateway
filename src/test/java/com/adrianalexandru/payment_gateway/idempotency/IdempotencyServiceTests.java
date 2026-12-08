package com.adrianalexandru.payment_gateway.idempotency;

import com.adrianalexandru.payment_gateway.TestcontainersConfiguration;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.InProgress;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Mismatch;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Proceed;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Replay;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class IdempotencyServiceTests {
	private static final String KEY = "fa-101";
	private static final String HASH = "hash-1";
	private static final String OTHER_HASH = "hash-2";
	private static final String PATH = "/pay";
	private static final String BODY = "{\"ok\":true}";
	
	@Autowired
	private IdempotencyService service;
	@Autowired
	private IdempotencyKeyRepository repository;
	
	@BeforeEach
	void clearAll() {
		repository.deleteAll();
	}
	
	@Test
	void newKeyProceeds() {
		IdempotencyResult result = service.begin(KEY, PATH, HASH);
		
		assertThat(result).isInstanceOf(Proceed.class);
	}
	
	@Test
	void sameKeyWhileInProgressReturnsInProgress() {
		service.begin(KEY, PATH, HASH);
		
		IdempotencyResult result = service.begin(KEY, PATH, HASH);
		
		assertThat(result).isEqualTo(new InProgress());
	}
	
	@Test
	void completedKeyIsReplayed() {
		IdempotencyResult original = service.begin(KEY, PATH, HASH);
		IdempotencyKey key = ((Proceed) original).idempotencyKey();
		service.complete(key, null, 201, BODY);
		
		IdempotencyResult retry = service.begin(KEY, PATH, HASH);
		
		assertThat(retry).isEqualTo(new Replay(201, BODY));
	}
	
	@Test
	void sameKeyDifferentBodyIsMismatch() {
		service.begin(KEY, PATH, HASH);
		
		IdempotencyResult result = service.begin(KEY, PATH, OTHER_HASH);
		
		assertThat(result).isEqualTo(new Mismatch());
	}
	
	@Test
	void releasedKeyCanBeRetried() {
		IdempotencyResult original = service.begin(KEY, PATH, HASH);
		IdempotencyKey key = ((Proceed) original).idempotencyKey();
		service.release(key);
		
		IdempotencyResult retry = service.begin(KEY, PATH, HASH);
		
		assertThat(retry).isInstanceOf(Proceed.class);
	}
}
