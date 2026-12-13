-- "אנשי קשר למייל": addresses the admin keeps for sending reports (secretary, office, customs agent, ...)
CREATE TABLE mail_contact (
    id               BIGSERIAL    PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    email            VARCHAR(254) NOT NULL,
    note             VARCHAR(100),
    default_selected BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order       INT          NOT NULL DEFAULT 0,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_mail_contact_email UNIQUE (email)
);
