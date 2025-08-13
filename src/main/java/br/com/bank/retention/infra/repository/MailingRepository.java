package br.com.bank.retention.infra.repository;

import br.com.bank.retention.domain.entity.Mailing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MailingRepository extends JpaRepository<Mailing, Long> {

    boolean existsByUniqueNumber(Long uniqueNumber);
}
