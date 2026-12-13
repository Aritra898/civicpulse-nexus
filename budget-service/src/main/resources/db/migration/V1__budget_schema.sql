CREATE TABLE department_budget (
    id               BIGSERIAL PRIMARY KEY,
    department       VARCHAR(80)   NOT NULL,
    fiscal_year      VARCHAR(9)    NOT NULL,
    allocated_amount NUMERIC(15,2) NOT NULL,
    spent_amount     NUMERIC(15,2) NOT NULL DEFAULT 0,
    version          BIGINT        NOT NULL DEFAULT 0,
    created_at       TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT uq_dept_year UNIQUE (department, fiscal_year)
);

CREATE TABLE expense (
    id          BIGSERIAL PRIMARY KEY,
    budget_id   BIGINT        NOT NULL REFERENCES department_budget(id),
    category    VARCHAR(40)   NOT NULL,
    amount      NUMERIC(12,2) NOT NULL,
    description VARCHAR(300),
    source_type VARCHAR(30)   NOT NULL,
    source_ref  VARCHAR(60)   NOT NULL UNIQUE,
    created_at  TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE TABLE audit_log (
    id         BIGSERIAL PRIMARY KEY,
    actor      VARCHAR(80) NOT NULL,
    action     VARCHAR(60) NOT NULL,
    entity     VARCHAR(40) NOT NULL,
    entity_id  VARCHAR(40),
    details    VARCHAR(500),
    created_at TIMESTAMP   NOT NULL DEFAULT now()
);

INSERT INTO department_budget (department, fiscal_year, allocated_amount, spent_amount)
VALUES ('Housing',   '2026-27', 2400000, 2088000),
       ('Health',    '2026-27', 5000000, 3100000),
       ('Education', '2026-27', 4200000, 2900000);