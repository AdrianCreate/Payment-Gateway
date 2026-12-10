package com.adrianalexandru.payment_gateway.bank;

import com.adrianalexandru.payment_gateway.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BankClientManualTests {
	
	@Autowired
	private BankClient bankClient;
	
	@Test
	void authorizesWithGoodCard() {
		BankAuthorizationRequest request = new BankAuthorizationRequest("4111111111111111", 12, 2030, "123", 5000);
		BankAuthorizationResponse response = bankClient.authorize(request, UUID.randomUUID().toString());
		assertThat(response.status()).isEqualTo("approved");
		assertThat(response.authorizationId()).startsWith("auth_");
	}
	
	@Test
	void declinesCardWithoutFunds() {
		BankAuthorizationRequest request = new BankAuthorizationRequest("5555555555554444", 9, 2030, "789", 5000);
		assertThatThrownBy(() -> bankClient.authorize(request, UUID.randomUUID().toString()))
				.isInstanceOf(BankDeclinedException.class)
				.extracting("errorCode")
				.isEqualTo("insufficient_funds");
	}
}
