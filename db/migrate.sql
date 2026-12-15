\set ON_ERROR_STOP on
BEGIN;
SELECT pg_advisory_xact_lock(32145003);
CREATE TABLE IF NOT EXISTS schema_history (
  version integer PRIMARY KEY,
  installed_at timestamptz NOT NULL DEFAULT now()
);
SELECT NOT EXISTS (SELECT 1 FROM schema_history WHERE version = 1) AS needs_v1 \gset
\if :needs_v1
  \ir migrations/V1__initial.sql
  INSERT INTO schema_history(version) VALUES (1);
\endif
SELECT NOT EXISTS (SELECT 1 FROM schema_history WHERE version = 2) AS needs_v2 \gset
\if :needs_v2
  \ir migrations/V2__variant.sql
  INSERT INTO schema_history(version) VALUES (2);
\endif
SELECT NOT EXISTS (SELECT 1 FROM schema_history WHERE version = 3) AS needs_v3 \gset
\if :needs_v3
  \ir migrations/V3__double_y.sql
  INSERT INTO schema_history(version) VALUES (3);
\endif
COMMIT;
