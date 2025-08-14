package br.com.bank.retention.application.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UploadController {

    ResponseEntity<Void> mailingFile(MultipartFile file) throws IOException;
}
