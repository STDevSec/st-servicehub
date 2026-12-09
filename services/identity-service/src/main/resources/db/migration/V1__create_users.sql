CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    name          VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'AGENT', 'CUSTOMER')),
    client_id     BIGINT,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    -- Una persona cliente siempre pertenece a un cliente; el personal, a ninguno.
    CHECK ((role = 'CUSTOMER') = (client_id IS NOT NULL))
);
