package com.adrianalexandru.payment_gateway.idempotency;

import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.InProgress;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Mismatch;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Proceed;
import com.adrianalexandru.payment_gateway.idempotency.IdempotencyResult.Replay;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class IdempotencyService {
	private final IdempotencyKeyRepository repository;
	
	public IdempotencyService(IdempotencyKeyRepository repo) {
		this.repository = repo;
	}
	
	public IdempotencyResult begin(String idempotencyKey, String requestPath, String requestHash) {
		Optional<IdempotencyKey> existingKey = repository.findByIdempotencyKeyAndRequestPath(idempotencyKey, requestPath);
		if (existingKey.isPresent()) {
			IdempotencyKey key = existingKey.get();
			if (!key.matches(requestHash)) {
				return new Mismatch();
			}
			if (key.isInProgress()) {
				return new InProgress();
			}
			return new Replay(key.getResponseCode(), key.getResponseBody());
		}
		
		IdempotencyKey newKey = new IdempotencyKey(idempotencyKey, requestPath, requestHash);
		try {
			IdempotencyKey savedKey = repository.saveAndFlush(newKey);
			return new Proceed(savedKey);
		} catch (DataIntegrityViolationException e) {
			return new InProgress();
		}
	}
	
	public void complete(IdempotencyKey key, UUID paymentId, int responseCode, String responseBody) {
		key.complete(paymentId, responseCode, responseBody);
		repository.save(key);
	}
	
	public void release(IdempotencyKey key) {
		if (!key.isInProgress()) {
			throw new IllegalStateException("Idempotency key " + key.getIdempotencyKey() + " is not in progress");
		}
		repository.delete(key);
	}
}
