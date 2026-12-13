package com.mtom.server.service;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

// Thrown when the name of a content is not valid
@SoapFault(faultCode = FaultCode.CLIENT)
public class InvalidContentNameException extends RuntimeException {

	public InvalidContentNameException(String name) {
		super("Invalid content name: '" + name + "'");
	}
}