package br.com.bank.retention.application.validator;

import org.springframework.web.multipart.MultipartFile;

public interface MailingValidator {

    void validateFile(MultipartFile file);
}
