package com.mnjlabs.sclad.mail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Send a report by e-mail. {@code format} is "pdf" (default) or "docx". */
public record ReportEmailRequest(
        @NotEmpty @Size(max = 10) List<@NotBlank @Email String> to,
        @Size(max = 2000) String message,
        String format
) {
}
