CREATE DATABASE IF NOT EXISTS ticket_learning
CHARACTER SET utf8mb4;

USE ticket_learning;

CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(60) NOT NULL,
    description VARCHAR(1000) NOT NULL DEFAULT '',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    INDEX idx_tickets_status (status)
    );

CREATE DATABASE IF NOT EXISTS ticket_learning_test
    CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS ticket_learning_test.tickets
    LIKE ticket_learning.tickets;