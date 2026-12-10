package com.adrianalexandru.payment_gateway.bank;

public class BankDeclinedException extends RuntimeException {
	private final String errorCode;
	
	public BankDeclinedException(String errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public String getErrorCode() {
		return errorCode;
	}
}
