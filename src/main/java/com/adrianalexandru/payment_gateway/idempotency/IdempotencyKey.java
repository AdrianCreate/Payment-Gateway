package com.adrianalexandru.payment_gateway.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKey {
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;
	@Column(name = "idempotency_key", nullable = false)
	private String idempotencyKey;
	@Column(name = "request_hash", nullable = false)
	private String requestHash;
	@Column(name = "request_path", nullable = false)
	private String requestPath;
	@Column(name = "response_code")
	private Integer responseCode;
	@Column(name = "response_body")
	private String responseBody;
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
	@Column(name = "locked_at")
	private Instant lockedAt;
	@Column(name = "payment_id")
	private UUID paymentId;
	
	protected IdempotencyKey() {
	}
	
	public IdempotencyKey(String idempotencyKey, String requestPath, String requestHash) {
		this.idempotencyKey = idempotencyKey;
		this.requestPath = requestPath;
		this.requestHash = requestHash;
		this.lockedAt = Instant.now();
		this.id = UUID.randomUUID();
	}
	
	public UUID getId() {
		return id;
	}
	
	public String getIdempotencyKey() {
		return idempotencyKey;
	}
	
	public String getRequestHash() {
		return requestHash;
	}
	
	public String getRequestPath() {
		return requestPath;
	}
	
	public Integer getResponseCode() {
		return responseCode;
	}
	
	public String getResponseBody() {
		return responseBody;
	}
	
	public Instant getCreatedAt() {
		return createdAt;
	}
	
	public Instant getLockedAt() {
		return lockedAt;
	}
	
	public UUID getPaymentId() {
		return paymentId;
	}
	
	public boolean isInProgress() {
		return lockedAt != null;
	}
	
	public boolean matches(String requestHash) {
		return this.requestHash.equals(requestHash);
	}
	
	public void complete(UUID paymentId, int responseCode, String responseBody) {
		if (!isInProgress()) {
			throw new IllegalStateException("Idempotency key " + idempotencyKey + " for " + requestPath + " is already completed");
		}
		this.paymentId = paymentId;
		this.responseCode = responseCode;
		this.responseBody = responseBody;
		this.lockedAt = null;
	}
}
