
CREATE TABLE ingredients (
                             id       BIGSERIAL PRIMARY KEY,
                             name     VARCHAR(100) NOT NULL UNIQUE,
                             category VARCHAR(50)  NOT NULL
);

CREATE TABLE recipes (
                         id                BIGSERIAL PRIMARY KEY,
                         title             VARCHAR(200) NOT NULL UNIQUE,
                         description       TEXT         NOT NULL,
                         prep_time_minutes INT          NOT NULL,
                         servings          INT          NOT NULL,
                         instructions      TEXT         NOT NULL
);

CREATE TABLE recipe_ingredients (
                                    id            BIGSERIAL PRIMARY KEY,
                                    recipe_id     BIGINT           NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
                                    ingredient_id BIGINT           NOT NULL REFERENCES ingredients(id) ON DELETE RESTRICT,
                                    quantity      DOUBLE PRECISION NOT NULL,
                                    unit          VARCHAR(50),
                                    CONSTRAINT uq_recipe_ingredient UNIQUE (recipe_id, ingredient_id)
);

CREATE INDEX idx_recipe_ingredients_recipe_id     ON recipe_ingredients(recipe_id);
CREATE INDEX idx_recipe_ingredients_ingredient_id ON recipe_ingredients(ingredient_id);