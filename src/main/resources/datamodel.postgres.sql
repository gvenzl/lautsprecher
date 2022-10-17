--
-- posts: hold posts
--
CREATE TABLE posts
(
  post_id      BIGINT                      NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  text         VARCHAR(4000),
  created_at   TIMESTAMP(0) WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

--
--  media_type: holds media mime types
--
CREATE TABLE media_types
(
  media_type_id    SMALLINT      NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  mime_type        VARCHAR(255)  NOT NULL,
  media_type       VARCHAR(255)  NOT NULL,
  file_extension   VARCHAR(6)    NOT NULL,
  CONSTRAINT media_types_uk_001
     UNIQUE (mime_type, file_extension)
);

--
-- media: holds media for posts (N:M relationship with posts)
--
CREATE TABLE media
(
  media_id        BIGINT        NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  media           BYTEA         NOT NULL,
  media_type_id   SMALLINT,
  CONSTRAINT media_media_types_fk_001
     FOREIGN KEY (media_type_id)
       REFERENCES media_types (media_type_id)
);

--
-- posts_media: stores media relationship in posts
--
CREATE TABLE posts_media
(
  post_id         BIGINT   NOT NULL,
  media_id        BIGINT   NOT NULL,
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
  platform_id           SMALLINT       NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  name                  VARCHAR(255)   NOT NULL,
  user_id               VARCHAR(255),
  user_name             VARCHAR(255),
  api_key               VARCHAR(255),
  api_key_secret        VARCHAR(255),
  access_token          VARCHAR(255),
  access_token_secret   VARCHAR(255),
  bearer_token          VARCHAR(255)
);

CREATE UNIQUE INDEX platform_uk_001 ON platforms
(
  api_key,
  api_key_secret,
  access_token,
  access_token_secret,
  bearer_token
);

--
-- twitter_user_metrics: stores user information from the platform
--
CREATE TABLE twitter_user_metrics
(
  user_id       INTEGER                      NOT NULL,
  user_name     VARCHAR(4000)                NOT NULL,
  pull_tms      TIMESTAMP(0) WITH TIME ZONE  NOT NULL,
  followers     BIGINT,
  following     BIGINT,
  tweets        BIGINT,
  listedCount   BIGINT
);

--
-- time_units: specifies time units
--
CREATE TABLE time_units
(
  unit_id   SMALLINT    NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  name      VARCHAR(10) NOT NULL
);

--
-- schedule: stores schedules information
--
CREATE TABLE schedules
(
  schedule_id    BIGINT  NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  post_id        BIGINT  NOT NULL,
  schedule_tms   TIMESTAMP(0) WITH TIME ZONE,
  iteration      NUMERIC,
  unit_id        SMALLINT,
  CONSTRAINT schedules_time_units_fk_001
     FOREIGN KEY (unit_id)
        REFERENCES time_units (unit_id),
  CONSTRAINT schedules_post_fk_002
     FOREIGN KEY (post_id)
        REFERENCES posts (post_id)
);

--
-- schedules_platforms: stores schedule per platform relationship
--
CREATE TABLE schedules_platforms
(
  schedule_id   INTEGER    NOT NULL,
  platform_id   SMALLINT   NOT NULL,
  CONSTRAINT schedules_platform_schedules_fk_001
     FOREIGN KEY (schedule_id)
        REFERENCES schedules (schedule_id),
  CONSTRAINT schedules_platforms_platform_fk_002
     FOREIGN KEY (platform_id)
        REFERENCES platforms (platform_id)
);

--
-- publications: stores a publication of a post
--
CREATE TABLE publications
(
  publication_id    BIGINT                        NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
  post_id           BIGINT                        NOT NULL,
  platform_id       SMALLINT                      NOT NULL,
  publication_tms   TIMESTAMP(0) WITH TIME ZONE   NOT NULL,
  CONSTRAINT publications_posts_fk_001
     FOREIGN KEY (post_id)
        REFERENCES posts (post_id),
  CONSTRAINT publications_platforms_fk_001
     FOREIGN KEY (platform_id)
        REFERENCES platforms (platform_id)
);

--
-- tweets: stores tweets
--
CREATE TABLE tweets
(
  tweet_id         VARCHAR(50)                   NOT NULL PRIMARY KEY,
  publication_id   BIGINT                        NOT NULL,
  tweet_tms        TIMESTAMP(0) WITH TIME ZONE   NOT NULL,
  CONSTRAINT tweets_publications_fs_001
     FOREIGN KEY (publication_id)
        REFERENCES publications (publication_id)
);

--
-- tweet_metrics: contains tweet metrics
--
CREATE TABLE tweet_metrics
(
  tweet_id                         VARCHAR(50)                   NOT NULL,
  pull_tms                         TIMESTAMP(0) WITH TIME ZONE   NOT NULL,
  public_retweet_count             BIGINT,
  public_reply_count               BIGINT,
  public_like_count                BIGINT,
  public_quote_count               BIGINT,
  non_public_impression_count      BIGINT,
  non_public_url_link_clicks       BIGINT,
  non_public_user_profile_clicks   BIGINT,
  organic_impression_count         BIGINT,
  organic_url_link_clicks          BIGINT,
  organic_user_profile_clicks      BIGINT,
  organic_retweet_count            BIGINT,
  organic_reply_count              BIGINT,
  organic_like_count               BIGINT,
  promoted_impression_count        BIGINT,
  promoted_url_link_clicks         BIGINT,
  promoted_user_profile_clicks     BIGINT,
  promoted_retweet_count           BIGINT,
  promoted_reply_count             BIGINT,
  promoted_like_count              BIGINT,
  PRIMARY KEY (tweet_id, pull_tms),
  CONSTRAINT tweet_metrics_tweets_fk_001
     FOREIGN KEY (tweet_id)
        REFERENCES tweets (tweet_id)
);
