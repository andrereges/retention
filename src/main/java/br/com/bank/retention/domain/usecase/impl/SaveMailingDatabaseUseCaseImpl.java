package br.com.bank.retention.domain.usecase.impl;

import br.com.bank.retention.application.controller.dto.MailingDTO;
import br.com.bank.retention.application.mapper.MailingMapper;
import br.com.bank.retention.domain.entity.Mailing;
import br.com.bank.retention.domain.usecase.SaveMailingDatabaseUseCase;
import br.com.bank.retention.infra.repository.MailingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class SaveMailingDatabaseUseCaseImpl implements SaveMailingDatabaseUseCase {

    private final MailingMapper mailingMapper;
    private final MailingRepository mailingRepository;

    @Transactional
    @Override
    public void execute(InputStream inputStream) {
        List<MailingDTO> mailingDTOList = mailingMapper.toDto(inputStream).stream().distinct().toList();

        List<Mailing> mailings = mailingDTOList
                .parallelStream()
                .filter(Objects::nonNull)
                .distinct()
                .filter(mailing -> !mailingRepository.existsByUniqueNumber(mailing.getUniqueNumber()))
                .map(mailingMapper::toEntity)
                .toList();

        log.info("Tentando salvar {} itens do mailing", mailings.size());
        mailingRepository.saveAll(mailings);
    }
}
