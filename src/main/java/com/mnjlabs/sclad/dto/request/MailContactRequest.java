package com.mnjlabs.sclad.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param defaultSelected ticked by default when sending a report by e-mail */
public record MailContactRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 100) String note,
        Boolean defaultSelected,
        Integer sortOrder,
        Boolean active
) {
    /** Pasted addresses often carry spaces — trim before validation. */
    public MailContactRequest {
        email = email == null ? null : email.strip();
    }
}
