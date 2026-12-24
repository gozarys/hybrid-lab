INSERT INTO users (id, email, display_name, created_at)
VALUES (1, 'dev@hybrid-lab.local', 'Athlète Démo', '2026-12-24T12:00:00Z');

INSERT INTO athlete_profiles (user_id, experience_level, primary_goal, available_days_mask)
VALUES (1, 'INTERMEDIATE', 'Conditionnement multi-sports', 127);

INSERT INTO sports (
    id, code, name, typical_rpe, cardio_load, lower_body_load,
    upper_body_load, core_load, neuromuscular_load
)
VALUES
    (1, 'CLIMBING', 'Escalade', 7, 1, 1, 3, 2, 2),
    (2, 'RUNNING', 'Course à pied', 8, 3, 3, 0, 1, 2),
    (3, 'BADMINTON', 'Badminton', 6, 3, 3, 2, 2, 3),
    (4, 'BOXING', 'Boxe', 7, 3, 2, 3, 2, 3);

INSERT INTO weekly_plans (id, user_id, week_start_date, status, fatigue_level, adaptation_note)
VALUES (1, 1, '2026-12-21', 'ACTIVE', 2, 'Semaine de démonstration multi-sports.');

INSERT INTO fixed_schedule_slots (id, user_id, sport_id, day_of_week, default_duration_min, default_rpe, is_active)
VALUES
    (1, 1, 1, 1, 90, 7, TRUE),
    (2, 1, 2, 2, 50, 8, TRUE),
    (3, 1, 3, 4, 60, 6, TRUE),
    (4, 1, 4, 6, 60, 7, TRUE);

INSERT INTO training_sessions (
    id, weekly_plan_id, sport_id, scheduled_date, session_type, source, status,
    planned_duration_min, planned_rpe, actual_duration_min, actual_rpe
)
VALUES
    (1, 1, 1, '2026-12-21', 'Bloc', 'FIXED', 'COMPLETED', 90, 7, 90, 7),
    (2, 1, 2, '2026-12-22', 'Fractionné', 'FIXED', 'COMPLETED', 50, 8, 50, 8),
    (3, 1, 3, '2026-12-24', 'Double', 'FIXED', 'PLANNED', 60, 6, NULL, NULL),
    (4, 1, 4, '2026-12-26', 'Sac', 'FIXED', 'PLANNED', 60, 7, NULL, NULL);

SELECT setval(pg_get_serial_sequence('users', 'id'), 1, TRUE);
SELECT setval(pg_get_serial_sequence('sports', 'id'), 4, TRUE);
SELECT setval(pg_get_serial_sequence('weekly_plans', 'id'), 1, TRUE);
SELECT setval(pg_get_serial_sequence('fixed_schedule_slots', 'id'), 4, TRUE);
SELECT setval(pg_get_serial_sequence('training_sessions', 'id'), 4, TRUE);
