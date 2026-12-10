package com.adrianalexandru.payment_gateway.bank;

public class BankUnavailableException extends RuntimeException {
	public BankUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}
}
