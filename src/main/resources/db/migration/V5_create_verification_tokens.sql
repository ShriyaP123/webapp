CREATE TABLE verification_tokens (
                                     id         BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     token      VARCHAR(255) NOT NULL UNIQUE,
                                     email      VARCHAR(255) NOT NULL,
                                     expires_at TIMESTAMP    NOT NULL,
                                     used       BOOLEAN      NOT NULL DEFAULT FALSE
);