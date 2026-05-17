CREATE TABLE IF NOT EXISTS syllabi (
                                       id VARCHAR(36) PRIMARY KEY,
                                       course_id VARCHAR(36) NOT NULL,
                                       file_name VARCHAR(255) NOT NULL,
                                       s3_bucket_name VARCHAR(255) NOT NULL,
                                       s3_object_key VARCHAR(255) NOT NULL,
                                       content_type VARCHAR(255),
                                       file_size BIGINT,
                                       url VARCHAR(1024),
                                       date_created DATETIME NOT NULL,
                                       date_updated DATETIME NOT NULL,
                                       FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);