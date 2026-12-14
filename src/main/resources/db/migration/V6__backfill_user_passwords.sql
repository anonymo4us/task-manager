UPDATE users
SET password_hash = '$2a$10$KNMiS7mRhX.9rvDQY9lnse2ZH22bzlxN84yPUKRjgaN25w9XNaiC2'
WHERE password_hash IS NULL;

ALTER TABLE users
    ALTER COLUMN email SET NOT NULL,
    ALTER COLUMN password_hash SET NOT NULL;

ALTER TABLE users
    ADD CONSTRAINT uk_users_email UNIQUE (email);