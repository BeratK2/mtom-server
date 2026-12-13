package com.mtom.server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.samples.mtom.schema.LoadContentRequest;
import org.springframework.ws.samples.mtom.schema.LoadContentResponse;
import org.springframework.ws.samples.mtom.schema.ObjectFactory;
import org.springframework.ws.samples.mtom.schema.StoreContentRequest;
import org.springframework.ws.soap.client.SoapFaultClientException;
import org.springframework.ws.soap.saaj.SaajSoapMessageFactory;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class MtomServerTests {
	@TempDir
	static Path storageDirectory;
	
	@DynamicPropertySource
	static void storageProperties(DynamicPropertyRegistry registry) {
		registry.add("mtom.storage-directory", () -> storageDirectory.toString());
	}
	
	private final ObjectFactory objectFactory = new ObjectFactory();
	
	@LocalServerPort 
	private int port;
	
	private WebServiceTemplate template;
	
	@BeforeEach
	void setup() throws Exception{
		SaajSoapMessageFactory messageFactory = new SaajSoapMessageFactory();
		messageFactory.afterPropertiesSet();
		this.template = new WebServiceTemplate(messageFactory);
		Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
		marshaller.setContextPath(ObjectFactory.class.getPackageName());
		marshaller.setMtomEnabled(true);
		marshaller.afterPropertiesSet();
		this.template.setMarshaller(marshaller);
		this.template.setUnmarshaller(marshaller);
		this.template.setDefaultUri("http://localhost:" + this.port + "/mtom-server/services");
	}
	
	// Test writing a file
	@Test 
	void storeContentWritesTheAttachment(@TempDir Path source) throws IOException{
		byte[] content = randomBytes(256 * 1024);
		Files.write(storageDirectory.resolve("load.tmp"), content);
		LoadContentRequest request = this.objectFactory.createLoadContentRequest();
		request.setName("load");

		LoadContentResponse response = (LoadContentResponse) this.template.marshalSendAndReceive(request);
		assertThat(response.getName()).isEqualTo("load");
		try (InputStream in = response.getContent().getInputStream()) {
			assertSameContent(in.readAllBytes(), content);
		}
	}
	
	// Test loading the file content
	@Test
	void loadContentReturnsTheAttachment() throws IOException {
		byte[] content = randomBytes(256 * 1024);
		Files.write(storageDirectory.resolve("load.tmp"), content);
		LoadContentRequest request = this.objectFactory.createLoadContentRequest();
		request.setName("load");

		LoadContentResponse response = (LoadContentResponse) this.template.marshalSendAndReceive(request);
		assertThat(response.getName()).isEqualTo("load");
		try (InputStream in = response.getContent().getInputStream()) {
			assertSameContent(in.readAllBytes(), content);
		}
	}
	
	// Test file not existing
	@Test
	void loadUnknownContentReturnsClientFault() {
		LoadContentRequest request = this.objectFactory.createLoadContentRequest();
		request.setName("does-not-exist");

		assertThatExceptionOfType(SoapFaultClientException.class)
			.isThrownBy(() -> this.template.marshalSendAndReceive(request))
			.withMessageContaining("does-not-exist");
	}
	
	// Test escaping storage directory
	@Test
	void storeContentCannotEscapeTheStorageDirectory(@TempDir Path source) throws IOException {
		StoreContentRequest request = this.objectFactory.createStoreContentRequest();
		request.setName("../escaped");
		request.setContent(dataHandler(source, randomBytes(16)));

		assertThatExceptionOfType(SoapFaultClientException.class)
			.isThrownBy(() -> this.template.marshalSendAndReceive(request))
			.withMessageContaining("Invalid content name");
		assertThat(storageDirectory.resolveSibling("escaped.tmp")).doesNotExist();
	}
	
	// Helper methods 
	private static DataHandler dataHandler(Path directory, byte[] content) throws IOException {
		Path file = Files.write(directory.resolve("content.bin"), content);
		return new DataHandler(new FileDataSource(file.toFile()));
	}

	private static void assertSameContent(byte[] actual, byte[] expected) {
		assertThat(actual.length).as("Content size").isEqualTo(expected.length);
		assertThat(Arrays.equals(actual, expected)).as("Same content").isTrue();
	}

	private static byte[] randomBytes(int size) {
		byte[] bytes = new byte[size];
		new Random(42).nextBytes(bytes);
		return bytes;
	}


}
