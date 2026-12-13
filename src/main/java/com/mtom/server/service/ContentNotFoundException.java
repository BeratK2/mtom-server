package com.mtom.server.service;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@SoapFault(faultCode = FaultCode.CLIENT)
public class ContentNotFoundException extends RuntimeException{
	public ContentNotFoundException(String name) {
		super("No content found with name '" + name + "'");
	}
}
