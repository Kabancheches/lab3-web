\if :needs_v1
  ALTER TABLE area_version ADD COLUMN legacy boolean NOT NULL DEFAULT false;
\else
  ALTER TABLE area_version ADD COLUMN legacy boolean NOT NULL DEFAULT true;
  ALTER TABLE area_version ALTER COLUMN legacy SET DEFAULT false;
  INSERT INTO area_version(dx, dy, angle) VALUES (0, 0, 0);
\endif

ALTER TABLE point_result ALTER COLUMN y TYPE numeric USING y::text::numeric;
