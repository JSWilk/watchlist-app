CREATE TABLE app_user(
    id            SERIAL        PRIMARY KEY,
    display_name  VARCHAR(100)  NOT NULL UNIQUE
);

CREATE TABLE title(
    id                    SERIAL        PRIMARY KEY,
    name                  VARCHAR(100)  NOT NULL,
    category              VARCHAR(50)   NOT NULL,
    length_minutes        INT,
    seasons               INT,
    provider              VARCHAR(50),
    watched               BOOLEAN       DEFAULT false
);
CREATE UNIQUE INDEX idx_title_unique_name_category
ON title (LOWER(name), category);

CREATE TABLE lists(
    id         SERIAL         PRIMARY KEY,
    name       VARCHAR(100)   NOT NULL,
    owner_id   INT            NOT NULL REFERENCES app_user(id),
    shared     BOOLEAN        DEFAULT false
);

CREATE TABLE list_entries(
    list_id               INT REFERENCES lists(id) ON DELETE CASCADE,
    title_id              INT REFERENCES title(id) ON DELETE CASCADE,
    PRIMARY KEY (list_id, title_id)
);

CREATE TABLE ratings(
    id        SERIAL  PRIMARY KEY,
    title_id  INT     NOT NULL REFERENCES title(id) ON DELETE CASCADE,
    user_id   INT     NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    value     INT     NOT NULL,
    UNIQUE (title_id, user_id)
);
