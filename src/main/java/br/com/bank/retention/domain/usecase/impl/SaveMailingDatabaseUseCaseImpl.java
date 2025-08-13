package br.com.bank.retention.domain.usecase.impl;

import br.com.bank.retention.application.controller.dto.MailingDTO;
import br.com.bank.retention.application.mapper.MailingMapper;
import br.com.bank.retention.application.validator.MailingValidator;
import br.com.bank.retention.domain.entity.Mailing;
import br.com.bank.retention.domain.usecase.SaveMailingDatabaseUseCase;
import br.com.bank.retention.infra.repository.MailingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class SaveMailingDatabaseUseCaseImpl implements SaveMailingDatabaseUseCase {

    private final MailingMapper mailingMapper;
    private final MailingValidator mailingValidator;
    private final MailingRepository mailingRepository;

    @Transactional
    @Override
    public void execute(MultipartFile file) {
        mailingValidator.validateFile(file);

        List<MailingDTO> mailingDTOList = mailingMapper.toDto(file).stream().distinct().toList();

        List<Mailing> mailings = mailingDTOList
                .parallelStream()
                .filter(Objects::nonNull)
                .distinct()
                .filter(mailing -> !mailingRepository.existsByUniqueNumber(mailing.getUniqueNumber()))
                .map(mailingMapper::toEntity)
                .toList();

        mailingRepository.saveAll(mailings);
    }
}
