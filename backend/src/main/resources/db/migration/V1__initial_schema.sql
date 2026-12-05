CREATE TABLE users (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    default_currency VARCHAR(3) NOT NULL,
    timezone VARCHAR(64) NOT NULL,
    status VARCHAR(16) NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_currency_email CHECK (
        char_length(default_currency) = 3
        AND default_currency = upper(default_currency)
        AND email = lower(email)
    )
);

CREATE TABLE categories (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    name VARCHAR(80) NOT NULL,
    color VARCHAR(7) NOT NULL,
    icon VARCHAR(40),
    CONSTRAINT uk_categories_user_name UNIQUE (user_id, name),
    CONSTRAINT uk_categories_id_user UNIQUE (id, user_id),
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_categories_color CHECK (
        char_length(color) = 7 AND substring(color, 1, 1) = '#'
    )
);

CREATE TABLE subscriptions (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    category_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    provider VARCHAR(120) NOT NULL,
    description VARCHAR(1000),
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    billing_cycle VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    started_on DATE,
    next_renewal_date DATE,
    auto_renewal BOOLEAN NOT NULL,
    payment_method_description VARCHAR(160),
    cancellation_url VARCHAR(500),
    notes VARCHAR(2000),
    CONSTRAINT uk_subscriptions_id_user UNIQUE (id, user_id),
    CONSTRAINT fk_subscriptions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_subscriptions_category_owner FOREIGN KEY (category_id, user_id)
        REFERENCES categories (id, user_id),
    CONSTRAINT ck_subscriptions_amount_currency CHECK (
        amount > 0 AND char_length(currency) = 3 AND currency = upper(currency)
    )
);
CREATE INDEX ix_subscriptions_user_status ON subscriptions (user_id, status);
CREATE INDEX ix_subscriptions_user_renewal ON subscriptions (user_id, next_renewal_date);
CREATE INDEX ix_subscriptions_category ON subscriptions (category_id);

CREATE TABLE free_trials (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    subscription_id UUID NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    converted_at TIMESTAMP WITH TIME ZONE,
    payment_details_provided BOOLEAN NOT NULL,
    expected_post_trial_price NUMERIC(19, 4) NOT NULL,
    auto_renewal BOOLEAN NOT NULL,
    status VARCHAR(16) NOT NULL,
    CONSTRAINT uk_free_trials_subscription UNIQUE (subscription_id),
    CONSTRAINT uk_free_trials_id_user UNIQUE (id, user_id),
    CONSTRAINT fk_free_trials_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_free_trials_subscription_owner FOREIGN KEY (subscription_id, user_id)
        REFERENCES subscriptions (id, user_id),
    CONSTRAINT ck_free_trials_dates CHECK (ends_at > starts_at),
    CONSTRAINT ck_free_trials_price CHECK (expected_post_trial_price > 0)
);
CREATE INDEX ix_free_trials_user_status ON free_trials (user_id, status);

CREATE TABLE reminders (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    subscription_id UUID NOT NULL,
    free_trial_id UUID,
    due_at TIMESTAMP WITH TIME ZONE NOT NULL,
    channel VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    message VARCHAR(500),
    sent_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uk_reminders_trial_due UNIQUE (free_trial_id, due_at),
    CONSTRAINT uk_reminders_id_user UNIQUE (id, user_id),
    CONSTRAINT fk_reminders_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reminders_subscription_owner FOREIGN KEY (subscription_id, user_id)
        REFERENCES subscriptions (id, user_id),
    CONSTRAINT fk_reminders_trial_owner FOREIGN KEY (free_trial_id, user_id)
        REFERENCES free_trials (id, user_id)
);
CREATE INDEX ix_reminders_user_status_due ON reminders (user_id, status, due_at);
CREATE INDEX ix_reminders_subscription ON reminders (subscription_id);
CREATE INDEX ix_reminders_trial_due ON reminders (free_trial_id, due_at);

CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    subscription_id UUID,
    reminder_id UUID,
    type VARCHAR(32) NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(1000),
    is_read BOOLEAN NOT NULL,
    read_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uk_notifications_reminder UNIQUE (reminder_id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_notifications_subscription_owner FOREIGN KEY (subscription_id, user_id)
        REFERENCES subscriptions (id, user_id),
    CONSTRAINT fk_notifications_reminder_owner FOREIGN KEY (reminder_id, user_id)
        REFERENCES reminders (id, user_id)
);
CREATE INDEX ix_notifications_user_read_created ON notifications (user_id, is_read, created_at);
CREATE INDEX ix_notifications_subscription ON notifications (subscription_id);

CREATE TABLE cancellation_records (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    subscription_id UUID NOT NULL,
    status VARCHAR(16) NOT NULL,
    reason VARCHAR(500),
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resolved_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_cancellations_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_cancellations_subscription_owner FOREIGN KEY (subscription_id, user_id)
        REFERENCES subscriptions (id, user_id)
);
CREATE INDEX ix_cancellations_user_requested ON cancellation_records (user_id, requested_at);
CREATE INDEX ix_cancellations_subscription ON cancellation_records (subscription_id);

CREATE TABLE subscription_payment_history (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id UUID NOT NULL,
    subscription_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(16) NOT NULL,
    paid_at TIMESTAMP WITH TIME ZONE,
    period_start DATE,
    period_end DATE,
    provider_reference VARCHAR(160),
    CONSTRAINT uk_payments_user_provider_reference UNIQUE (user_id, provider_reference),
    CONSTRAINT fk_payments_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_payments_subscription_owner FOREIGN KEY (subscription_id, user_id)
        REFERENCES subscriptions (id, user_id),
    CONSTRAINT ck_payments_amount_currency_period CHECK (
        amount >= 0
        AND char_length(currency) = 3
        AND currency = upper(currency)
        AND (period_end IS NULL OR period_start IS NULL OR period_end >= period_start)
    )
);
CREATE INDEX ix_payments_user_paid_at ON subscription_payment_history (user_id, paid_at);
CREATE INDEX ix_payments_subscription_paid_at ON subscription_payment_history (subscription_id, paid_at);
