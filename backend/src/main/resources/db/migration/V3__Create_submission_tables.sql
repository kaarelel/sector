CREATE TABLE IF NOT EXISTS user_submission (
                                               id BIGSERIAL PRIMARY KEY,
                                               name VARCHAR(200) NOT NULL,
                                               agree BOOLEAN NOT NULL,
                                               created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_submission_sector (
                                                      submission_id BIGINT NOT NULL REFERENCES user_submission(id) ON DELETE CASCADE,
                                                      sector_id BIGINT NOT NULL REFERENCES sector(id) ON DELETE CASCADE,
                                                      PRIMARY KEY (submission_id, sector_id)
);