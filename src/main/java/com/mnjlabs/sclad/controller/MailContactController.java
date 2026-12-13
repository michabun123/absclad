package com.mnjlabs.sclad.controller;

import com.mnjlabs.sclad.dto.request.MailContactRequest;
import com.mnjlabs.sclad.dto.response.MailContactResponse;
import com.mnjlabs.sclad.service.MailContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** E-mail address book. Reading: any signed-in user (send dialog); changes: ADMIN (see SecurityConfig). */
@RestController
@RequestMapping("/api/v1/mail-contacts")
@Tag(name = "Mail contacts", description = "Addresses offered when a report is sent by e-mail (אנשי קשר למייל)")
public class MailContactController {

    private final MailContactService contacts;

    public MailContactController(MailContactService contacts) {
        this.contacts = contacts;
    }

    @GetMapping
    @Operation(summary = "All addresses, including inactive ones")
    public List<MailContactResponse> list() {
        return contacts.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an address (ADMIN)")
    public MailContactResponse create(@Valid @RequestBody MailContactRequest req) {
        return contacts.create(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Change an address (ADMIN)")
    public MailContactResponse update(@PathVariable Long id, @Valid @RequestBody MailContactRequest req) {
        return contacts.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an address (ADMIN)")
    public void delete(@PathVariable Long id) {
        contacts.delete(id);
    }
}
