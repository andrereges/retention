package br.com.bank.retention.application.controller.impl;

import br.com.bank.retention.application.controller.UploadController;
import br.com.bank.retention.application.validator.MailingValidator;
import br.com.bank.retention.domain.usecase.SaveMailingDatabaseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/v1/upload")
@RequiredArgsConstructor
public class UploadControllerImpl implements UploadController {

    private final SaveMailingDatabaseUseCase saveMailingDatabaseUseCase;
    private final MailingValidator mailingValidator;

    @PostMapping("mailing")
    @Override
    public ResponseEntity<Void> mailingFile(MultipartFile file) throws IOException {
        mailingValidator.validateFile(file);
        saveMailingDatabaseUseCase.execute(file.getInputStream());

        return ResponseEntity.ok().build();
    }
}
