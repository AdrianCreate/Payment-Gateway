package com.adrianalexandru.payment_gateway.bank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Set;

@Component
public class BankClient {
	private static final Set<String> DECLINE_CODES = Set.of("insufficient_funds", "card_expired", "invalid_cvv");
	private final RestClient restClient;
	
	public BankClient(RestClient.Builder builder, @Value("${bank.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}
	
	public BankAuthorizationResponse authorize(BankAuthorizationRequest request, String idempotencyKey) {
		try {
			return restClient.post()
					.uri("/api/v1/authorizations")
					.header("Idempotency-Key", idempotencyKey)
					.body(request)
					.retrieve()
					.body(BankAuthorizationResponse.class);
		} catch (HttpClientErrorException e) {
			BankErrorResponse error = parseErrorBody(e);
			if (error == null || error.error() == null) {
				throw new BankRejectedException("unknown", "Bank rejected request with status " + e.getStatusCode());
			}
			if (DECLINE_CODES.contains(error.error())) {
				throw new BankDeclinedException(error.error(), error.message());
			} else {
				throw new BankRejectedException(error.error(), error.message());
			}
		} catch (HttpServerErrorException e) {
			throw new BankUnavailableException("Bank returned " + e.getStatusCode(), e);
		} catch (ResourceAccessException e) {
			throw new BankUnavailableException("Bank did not respond", e);
		}
	}
	
	private BankErrorResponse parseErrorBody(HttpClientErrorException exception) {
		try {
			return exception.getResponseBodyAs(BankErrorResponse.class);
		} catch (Exception e) {
			return null;
		}
	}
}
