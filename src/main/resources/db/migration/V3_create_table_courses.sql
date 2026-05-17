CREATE TABLE IF NOT EXISTS courses (
                                       id VARCHAR(36) PRIMARY KEY,
                                       department_code VARCHAR(6) NOT NULL,
                                       number VARCHAR(6) NOT NULL,
                                       title VARCHAR(255) NOT NULL,
                                       credit_hours INT NOT NULL,
                                       classification VARCHAR(20) NOT NULL,
                                       description VARCHAR(2000),
                                       prerequisites VARCHAR(512),
                                       has_syllabus BOOLEAN NOT NULL DEFAULT false,
                                       date_created DATETIME NOT NULL,
                                       date_updated DATETIME NOT NULL,
                                       UNIQUE KEY uk_dept_number (department_code, number)
);