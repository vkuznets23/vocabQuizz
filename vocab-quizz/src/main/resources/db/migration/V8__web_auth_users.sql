-- Web login (phase 1): email + password alongside existing Telegram users.
-- Telegram-only rows keep email/password_hash NULL until they register or link.

ALTER TABLE users
    ADD COLUMN email VARCHAR(255) NULL,
    ADD COLUMN password_hash VARCHAR(255) NULL;

-- Allow users who sign up on the web before linking Telegram.
ALTER TABLE users
    ALTER COLUMN telegram_user_id DROP NOT NULL;

-- One account per email (case-insensitive). Partial index: only rows with email set.
-- Many telegram-only users may have email NULL — they are not part of this rule.
CREATE UNIQUE INDEX uq_users_email_lower
    ON users (LOWER(email))
    WHERE email IS NOT NULL;