package br.com.bank.retention.application.controller.impl;

import br.com.bank.retention.application.controller.UploadController;
import br.com.bank.retention.domain.usecase.SaveMailingDatabaseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/upload")
@RequiredArgsConstructor
public class UploadControllerImpl implements UploadController {

    private final SaveMailingDatabaseUseCase saveMailingDatabaseUseCase;

    @PostMapping("mailing")
    @Override
    public ResponseEntity<Void> mailingFile(MultipartFile file) {
        saveMailingDatabaseUseCase.execute(file);

        return ResponseEntity.ok().build();
    }
}
