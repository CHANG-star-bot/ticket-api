CREATE TABLE users(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL ,
    role VARCHAR(60) not null ,
    CONSTRAINT chk_users_role
                  CHECK ( role IN ('STUDENT', 'REPAIRER', 'ADMIN') )
);

ALTER TABLE tickets
    ADD COLUMN reporter_id BIGINT NULL,
    ADD COLUMN assignee_id BIGINT NULL;

ALTER TABLE tickets
    ADD CONSTRAINT fk_tickets_reporter
        FOREIGN KEY (reporter_id) REFERENCES users(id),
    ADD CONSTRAINT fk_tickets_assignee
        FOREIGN KEY (assignee_id) REFERENCES users(id);