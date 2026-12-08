CREATE SEQUENCE application_seq START WITH 1000 INCREMENT BY 1;

CREATE TABLE service_application (
    id                 BIGSERIAL PRIMARY KEY,
    application_number VARCHAR(20) NOT NULL UNIQUE,
    citizen_id         BIGINT        NOT NULL,
    applicant_name     VARCHAR(120) NOT NULL,
    service_type       VARCHAR(30) NOT NULL,
    status             VARCHAR(30) NOT NULL,
    form_data          JSONB         NOT NULL,
    department_code    VARCHAR(20),
    sla_due_at         TIMESTAMP,
    remarks            VARCHAR(500),
    submitted_at       TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at         TIMESTAMP,
    version            BIGINT        NOT NULL DEFAULT 0
);
CREATE INDEX idx_app_citizen ON service_application(citizen_id);
CREATE INDEX idx_app_status ON service_application(status);

CREATE TABLE application_document (
    id                BIGSERIAL PRIMARY KEY,
    application_id    BIGINT NOT NULL REFERENCES service_application(id) ON DELETE CASCADE,
    document_type     VARCHAR(40) NOT NULL,
    original_name     VARCHAR(200) NOT NULL,
    stored_path       VARCHAR(400) NOT NULL,
    content_type      VARCHAR(80) NOT NULL,
    size_bytes        BIGINT        NOT NULL,
    sha256            CHAR(64)      NOT NULL,
    status            VARCHAR(20) NOT NULL,
    verified_by       VARCHAR(80),
    verified_at       TIMESTAMP,
    rejection_reason VARCHAR(300),
    uploaded_at       TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE approval_history (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT       NOT NULL REFERENCES service_application(id),
    from_status    VARCHAR(30),
    to_status      VARCHAR(30) NOT NULL,
    action_by      VARCHAR(80) NOT NULL,
    action_role    VARCHAR(30) NOT NULL,
    comment        VARCHAR(500),
    action_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE certificate (
    id                 BIGSERIAL PRIMARY KEY,
    certificate_number VARCHAR(20) NOT NULL UNIQUE,
    application_id     BIGINT       NOT NULL UNIQUE REFERENCES service_application(id),
    issued_to          VARCHAR(120) NOT NULL,
    service_type       VARCHAR(30) NOT NULL,
    pdf_path           VARCHAR(400) NOT NULL,
    sha256_hash        CHAR(64)     NOT NULL,
    signature          TEXT         NOT NULL,
    signed_by          VARCHAR(80) NOT NULL,
    issued_at          TIMESTAMP    NOT NULL DEFAULT now(),
    download_count     INT          NOT NULL DEFAULT 0,
    revoked            BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE permit (
    id              BIGSERIAL PRIMARY KEY,
    permit_number   VARCHAR(20) NOT NULL UNIQUE,
    application_id BIGINT        NOT NULL UNIQUE REFERENCES service_application(id),
    business_name   VARCHAR(150) NOT NULL,
    trade_category VARCHAR(40) NOT NULL,
    business_address VARCHAR(300) NOT NULL,
    fee_amount      NUMERIC(10,2) NOT NULL,
    valid_from      DATE         NOT NULL,
    valid_until     DATE         NOT NULL,
    status          VARCHAR(20) NOT NULL
);
CREATE INDEX idx_permit_valid_until ON permit(valid_until);

CREATE TABLE download_log (
    id             BIGSERIAL PRIMARY KEY,
    certificate_id BIGINT       NOT NULL REFERENCES certificate(id),
    downloaded_by VARCHAR(80) NOT NULL,
    ip_address     VARCHAR(45),
    downloaded_at TIMESTAMP     NOT NULL DEFAULT now()
);