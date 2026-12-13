package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.domain.MailContact;
import com.mnjlabs.sclad.dto.request.MailContactRequest;
import com.mnjlabs.sclad.dto.response.MailContactResponse;
import com.mnjlabs.sclad.exception.ConflictException;
import com.mnjlabs.sclad.exception.NotFoundException;
import com.mnjlabs.sclad.repository.MailContactRepository;
import com.mnjlabs.sclad.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** "אנשי קשר למייל" — the e-mail address book offered when a report is sent by e-mail. */
@Service
@Transactional(readOnly = true)
public class MailContactService {

    private static final Logger log = LoggerFactory.getLogger(MailContactService.class);
    static final String NOT_FOUND = "error.mailContact.notFound";
    static final String EXISTS = "error.mailContact.exists";

    private final MailContactRepository contacts;
    private final CurrentUser currentUser;

    public MailContactService(MailContactRepository contacts, CurrentUser currentUser) {
        this.contacts = contacts;
        this.currentUser = currentUser;
    }

    public List<MailContactResponse> list() {
        return contacts.findAllByOrderBySortOrderAscNameAsc().stream().map(MailContactResponse::of).toList();
    }

    @Transactional
    public MailContactResponse create(MailContactRequest req) {
        String email = normaliseEmail(req.email());
        if (contacts.existsByEmailIgnoreCase(email)) {
            throw new ConflictException(EXISTS, "Address " + email + " already exists", email);
        }
        MailContact c = new MailContact();
        apply(req, c, email);
        if (req.sortOrder() == null) {
            c.setSortOrder(contacts.findAll().stream().mapToInt(MailContact::getSortOrder).max().orElse(0) + 10);
        }
        MailContact saved = contacts.save(c);
        log.info("Mail contact {} added by {}", saved.getId(), currentUser.username());   // no address in the log
        return MailContactResponse.of(saved);
    }

    @Transactional
    public MailContactResponse update(Long id, MailContactRequest req) {
        MailContact c = find(id);
        String email = normaliseEmail(req.email());
        if (contacts.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException(EXISTS, "Address " + email + " already exists", email);
        }
        apply(req, c, email);
        log.info("Mail contact {} updated by {}", id, currentUser.username());
        return MailContactResponse.of(c);
    }

    @Transactional
    public void delete(Long id) {
        contacts.delete(find(id));
        log.info("Mail contact {} deleted by {}", id, currentUser.username());
    }

    private MailContact find(Long id) {
        return contacts.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND, id));
    }

    private static void apply(MailContactRequest req, MailContact c, String email) {
        c.setName(req.name().strip());
        c.setEmail(email);
        c.setNote(JobRoleService.blankToNull(req.note()));
        if (req.defaultSelected() != null) {
            c.setDefaultSelected(req.defaultSelected());
        }
        if (req.sortOrder() != null) {
            c.setSortOrder(req.sortOrder());
        }
        if (req.active() != null) {
            c.setActive(req.active());
        }
    }

    static String normaliseEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
