ALTER TABLE sports
    ADD COLUMN typical_rpe SMALLINT NOT NULL DEFAULT 5
        CONSTRAINT ck_sports_typical_rpe CHECK (typical_rpe BETWEEN 1 AND 10),
    ADD COLUMN cardio_load SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT ck_sports_cardio_load CHECK (cardio_load BETWEEN 0 AND 3),
    ADD COLUMN lower_body_load SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT ck_sports_lower_body_load CHECK (lower_body_load BETWEEN 0 AND 3),
    ADD COLUMN upper_body_load SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT ck_sports_upper_body_load CHECK (upper_body_load BETWEEN 0 AND 3),
    ADD COLUMN core_load SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT ck_sports_core_load CHECK (core_load BETWEEN 0 AND 3),
    ADD COLUMN neuromuscular_load SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT ck_sports_neuromuscular_load CHECK (neuromuscular_load BETWEEN 0 AND 3);
