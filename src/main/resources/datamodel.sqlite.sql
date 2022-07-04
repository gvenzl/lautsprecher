--
-- posts: hold posts
--
CREATE TABLE posts
(
  post_id      NOT NULL PRIMARY KEY,
  text         ,
  created_at   NOT NULL
);

--
--  media_type: holds media mime types
--
CREATE TABLE media_types
(
  media_type_id    NOT NULL PRIMARY KEY,
  mime_type        NOT NULL,
  media_type       NOT NULL,
  file_extension   NOT NULL,
  CONSTRAINT media_types_uk_001
     UNIQUE (mime_type, file_extension)
);

--
-- media: holds media for posts (N:M relationship with posts)
--
CREATE TABLE media
(
  media_id        NOT NULL PRIMARY KEY,
  media           NOT NULL,
  media_type_id   ,
  CONSTRAINT media_media_types_fk_001
     FOREIGN KEY (media_type_id)
       REFERENCES media_types (media_type_id)
);

--
-- posts_media: stores media relationship in posts
--
CREATE TABLE posts_media
(
  post_id         NOT NULL,
  media_id        NOT NULL,
  CONSTRAINT posts_media_posts_fk_001
     FOREIGN KEY (post_id)
        REFERENCES posts (post_id),
  CONSTRAINT post_media_media_fk_002
     FOREIGN KEY (media_id)
        REFERENCES media (media_id)
);

CREATE UNIQUE INDEX posts_media_pk ON posts_media (post_id, media_id);

--
-- platforms: lists platforms and their access patterns
--
CREATE TABLE platforms
(
  platform_id           NOT NULL PRIMARY KEY,
  name                  NOT NULL,
  user_id               ,
  api_key               ,
  api_secret_key        ,
  access_token          ,
  access_token_secret   ,
  bearer_token
);

CREATE UNIQUE INDEX platform_uk_001 ON platforms
(
  api_key,
  api_secret_key,
  access_token,
  access_token_secret,
  bearer_token
);

--
-- posts_platforms: stores posts per platform relationship
--
CREATE TABLE posts_platforms
(
  post_id         NOT NULL,
  platform_id     NOT NULL,
  CONSTRAINT posts_platform_posts_fk_001
     FOREIGN KEY (post_id)
        REFERENCES posts (post_id),
  CONSTRAINT post_platforms_platform_fk_002
     FOREIGN KEY (platform_id)
        REFERENCES platforms (platform_id)
);

--
-- twitter_user_metrics: stores user information from the platform
--
CREATE TABLE twitter_user_metrics
(
  user_id     NOT NULL,
  user_name   NOT NULL,
  pull_tms    NOT NULL,
  followers   ,
  following   ,
  tweets      ,
  listedCount
);

--
-- time_units: specifies time units
--
CREATE TABLE time_units
(
  unit_id   NOT NULL PRIMARY KEY,
  name      NOT NULL
);

--
-- schedule: stores schedule information
--
CREATE TABLE schedule
(
  schedule_id    NOT NULL PRIMARY KEY,
  post_id        NOT NULL,
  unit_id        NOT NULL,
  CONSTRAINT schedule_time_units_fk_001
     FOREIGN KEY (unit_id)
        REFERENCES time_units (unit_id)
);
