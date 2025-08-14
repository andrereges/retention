package br.com.bank.retention.domain.usecase;

import java.io.InputStream;

public interface SaveMailingDatabaseUseCase {

    void execute(InputStream inputStream);
}
