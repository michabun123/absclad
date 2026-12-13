package com.mnjlabs.sclad.repository;

import com.mnjlabs.sclad.domain.MailContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MailContactRepository extends JpaRepository<MailContact, Long> {

    List<MailContact> findAllByOrderBySortOrderAscNameAsc();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
