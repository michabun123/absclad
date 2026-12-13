package com.mnjlabs.sclad.dto.response;

import com.mnjlabs.sclad.domain.MailContact;

public record MailContactResponse(Long id, String name, String email, String note, boolean defaultSelected,
                                  int sortOrder, boolean active) {

    public static MailContactResponse of(MailContact c) {
        return new MailContactResponse(c.getId(), c.getName(), c.getEmail(), c.getNote(), c.isDefaultSelected(),
                c.getSortOrder(), c.isActive());
    }
}
