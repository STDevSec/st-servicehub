-- client_id, author_id y assignee_id son de otros servicios: se guardan sin llave foránea.
CREATE TABLE tickets (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(120)  NOT NULL,
    description VARCHAR(2000) NOT NULL,
    status      VARCHAR(20)   NOT NULL CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    priority    VARCHAR(20)   NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    client_id   BIGINT        NOT NULL,
    author_id   BIGINT        NOT NULL,
    assignee_id BIGINT,
    created_at  TIMESTAMPTZ   NOT NULL,
    version     BIGINT        NOT NULL
);

CREATE INDEX idx_tickets_client ON tickets (client_id, id DESC);

CREATE TABLE ticket_comments (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ticket_id   BIGINT        NOT NULL REFERENCES tickets (id),
    author_id   BIGINT        NOT NULL,
    author_role VARCHAR(20)   NOT NULL,
    body        VARCHAR(1000) NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_comments_ticket ON ticket_comments (ticket_id, id);
