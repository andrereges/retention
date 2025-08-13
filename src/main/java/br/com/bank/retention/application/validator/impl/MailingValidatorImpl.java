package br.com.bank.retention.application.validator.impl;

import br.com.bank.retention.application.validator.MailingValidator;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class MailingValidatorImpl implements MailingValidator {

    private static final String ACCEPT_EXTENSION_FILE = "xlsx";
    private static final Integer MAX_SIZE_FILE_KB = 1024;
    private static final Integer VALUE_KB = 1024;

    @Override
    public void validateFile(MultipartFile file) {
        if (!getFileExtension(file.getOriginalFilename()).equals(ACCEPT_EXTENSION_FILE)) {
            throw new IllegalArgumentException("Formato inválido. Somente arquivos .xlsx são aceitos.");
        }

        if (convertFileSizeByteToKb(file.getSize()) > MAX_SIZE_FILE_KB) {
            throw new IllegalArgumentException("Arquivo excede o tamanho máximo de 1MB.");
        }
    }

    private Long convertFileSizeByteToKb(Long size) {
        return size / VALUE_KB;
    }

    private static String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }

        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
