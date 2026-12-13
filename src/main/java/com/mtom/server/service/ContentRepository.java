package com.mtom.server.service;

import java.io.File;
import java.io.IOException;

import jakarta.activation.DataHandler;

// A repository for binary content identified by name
public interface ContentRepository {
	// Return file that holds content with name GET
	File loadContent(String name);
	
	// Store content with name,replacing previous content UPDATE/POST
	void storeContent(String name, DataHandler content) throws IOException;
}
