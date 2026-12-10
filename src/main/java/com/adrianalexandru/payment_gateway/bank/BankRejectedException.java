package com.adrianalexandru.payment_gateway.bank;

public class BankRejectedException extends RuntimeException {
	private final String errorCode;
	
	public BankRejectedException(String errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public String getErrorCode() {
		return errorCode;
	}
}
