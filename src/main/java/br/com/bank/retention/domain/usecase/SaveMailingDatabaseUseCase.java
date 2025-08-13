package br.com.bank.retention.domain.usecase;

import org.springframework.web.multipart.MultipartFile;

public interface SaveMailingDatabaseUseCase {

    void execute(MultipartFile file);
}
