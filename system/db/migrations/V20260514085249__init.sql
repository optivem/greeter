-- One row per greeting served: the JSONPlaceholder user that was greeted, and when.
CREATE TABLE greetings (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(255) NOT NULL,
  greeted_at TIMESTAMPTZ NOT NULL
);
