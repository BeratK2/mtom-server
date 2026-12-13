package com.mtom.server.ws;

import java.io.File;
import java.io.IOException;

import org.springframework.util.Assert;
import org.springframework.ws.samples.mtom.schema.LoadContentRequest;
import org.springframework.ws.samples.mtom.schema.LoadContentResponse;
import org.springframework.ws.samples.mtom.schema.ObjectFactory;
import org.springframework.ws.samples.mtom.schema.StoreContentRequest;
import org.springframework.ws.samples.mtom.schema.StoreContentResponse;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.mtom.server.service.ContentRepository;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;

@Endpoint
public class ContentRepositoryEndpoint {

	private final ContentRepository contentRepository;

	private final ObjectFactory objectFactory;

	public ContentRepositoryEndpoint(ContentRepository contentRepository) {
		Assert.notNull(contentRepository, "'contentRepository' must not be null");
		this.contentRepository = contentRepository;
		this.objectFactory = new ObjectFactory();
	}

	// Store content
	@PayloadRoot(localPart = "StoreContentRequest", namespace = "http://www.springframework.org/spring-ws/samples/mtom")
	@ResponsePayload
	public StoreContentResponse store(@RequestPayload StoreContentRequest storeContentRequest) throws IOException {
		this.contentRepository.storeContent(storeContentRequest.getName(), storeContentRequest.getContent());
		StoreContentResponse response = this.objectFactory.createStoreContentResponse();
		response.setMessage("Success");
		return response;
	}

	// Load content
	@PayloadRoot(localPart = "LoadContentRequest", namespace = "http://www.springframework.org/spring-ws/samples/mtom")
	@ResponsePayload
	public LoadContentResponse load(@RequestPayload LoadContentRequest loadContentRequest) {
		LoadContentResponse response = this.objectFactory.createLoadContentResponse();
		File contentFile = this.contentRepository.loadContent(loadContentRequest.getName());
		DataHandler dataHandler = new DataHandler(new FileDataSource(contentFile));
		response.setName(loadContentRequest.getName());
		response.setContent(dataHandler);
		return response;
	}
}