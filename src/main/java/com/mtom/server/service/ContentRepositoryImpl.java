package com.mtom.server.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mtom.server.config.MtomServerProperties;

import jakarta.activation.DataHandler;


@Service
public class ContentRepositoryImpl implements ContentRepository{
	private static final Logger logger = LoggerFactory.getLogger(ContentRepositoryImpl.class);

	private final Path storageDirectory;
	
	ContentRepositoryImpl(MtomServerProperties mtomServerProperties){
		this.storageDirectory = mtomServerProperties.getStorageDirectory().toAbsolutePath().normalize();
	}
	
	// Load content from given file
	@Override
	public File loadContent(String name) {
		Path file = resolve(name);
		if (!Files.isRegularFile(file)) {
			throw new ContentNotFoundException(name);
		}
		return file.toFile();
	}
	
	// Update content with given text
	@Override
	public void storeContent(String name, DataHandler content) throws IOException{
		Path file = resolve(name);
		logger.info("Storing content in file: {}", file);
		
		try (InputStream in = content.getInputStream()) {
			Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
		}
		logger.info("Contatent stored.");
	}
	
	// Makes sure file cannot point outside of directory (NEED TO BREAK OUT OF THIS)
	private Path resolve(String name) {
		if (name == null || name.isBlank()) {
			throw new InvalidContentNameException(name);
		}
		Path file = this.storageDirectory.resolve(name + ".tmp").normalize();
		if (!this.storageDirectory.equals(file.getParent())) {
			throw new InvalidContentNameException(name);
		}
		return file;
	}
}
