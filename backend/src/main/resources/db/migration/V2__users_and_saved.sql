CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       email         VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE saved_recipes (
                               user_id    BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                               recipe_id  BIGINT      NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
                               saved_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               PRIMARY KEY (user_id, recipe_id)
);

CREATE TABLE user_pantry_items (
                                   user_id       BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                   ingredient_id BIGINT      NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
                                   added_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                   PRIMARY KEY (user_id, ingredient_id)
);