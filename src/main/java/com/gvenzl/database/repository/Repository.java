/*
 * Since: July 2022
 * Author: gvenzl
 * Name: Repository.java
 * Description:
 *
 * Copyright 2022 Gerald Venzl
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.gvenzl.database.repository;

import com.gvenzl.database.repository.records.Media;
import com.gvenzl.database.repository.records.Platform;
import com.gvenzl.database.repository.records.Publication;
import com.gvenzl.database.repository.records.ScheduledPost;
import com.gvenzl.social.SocialPlatform;
import com.gvenzl.social.twitter.Tweet;
import com.gvenzl.social.twitter.User;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Repository {

    private static Repository INSTANCE;
    private Connection conn;
    private Repository() {}
    public static Repository getInstance() {
        if(INSTANCE == null) {
            INSTANCE = new Repository();
        }
        return INSTANCE;
    }


    public Repository(Connection conn) {
        this.conn = conn;
        INSTANCE = this;
    }

    public void storeTwitterCredentials(String userName, String apiKey, String apiKeySecret,
                                        String accessToken, String accessTokenSecret)
            throws SQLException {
        storeSocialCredentials(SocialPlatform.TWITTER, userName, apiKey, apiKeySecret, accessToken, accessTokenSecret);
    }

    public void storeTwitterBearerToken(String bearerToken) throws SQLException {
        var stmt =
                conn.prepareStatement("UPDATE platforms SET bearer_token=? WHERE name=?");
        stmt.setString(1, bearerToken);
        stmt.setString(2, SocialPlatform.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    public void storeTweet(BigInteger publicationId, Tweet tweet) throws SQLException {

        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {

            var sql = "INSERT INTO tweets (publication_id, tweet_id, tweet_tms) VALUES (?,?, CURRENT_TIMESTAMP)";
            var stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(publicationId));
            stmt.setString(2, tweet.getId());
            stmt.execute();

            storeTweetMetrics(tweet);

            conn.commit();
        }
        catch (SQLException e) {
            conn.rollback();
            throw e;
        }
        finally {
            conn.setAutoCommit(autoCommit);
        }
    }

    public void storeTweetMetrics(Tweet tweet) throws SQLException {

        String sql = "";
        final String sqlWithAutorizedAndPromotion =
                "INSERT INTO tweet_metrics (tweet_id, pull_tms," +
                " public_retweet_count, public_reply_count, public_like_count, public_quote_count," +
                " non_public_impression_count, non_public_url_link_clicks, non_public_user_profile_clicks," +
                " organic_impression_count, organic_url_link_clicks, organic_user_profile_clicks," +
                " organic_retweet_count, organic_reply_count, organic_like_count," +
                " promoted_impression_count, promoted_url_link_clicks, promoted_user_profile_clicks," +
                " promoted_retweet_count, promoted_reply_count, promoted_like_count)" +
                " VALUES (?,CURRENT_TIMESTAMP," +
                " ?, ?, ?, ?," +
                " ?,?,?," +
                " ?,?,?," +
                " ?,?,?" +
                " ?,?,?," +
                " ?,?,?)";

        final String sqlAuthorizedMetrics =
                "INSERT INTO tweet_metrics (tweet_id, pull_tms," +
                " public_retweet_count, public_reply_count, public_like_count, public_quote_count," +
                " non_public_impression_count, non_public_url_link_clicks, non_public_user_profile_clicks," +
                " organic_impression_count, organic_url_link_clicks, organic_user_profile_clicks," +
                " organic_retweet_count, organic_reply_count, organic_like_count)" +
                " VALUES (?,CURRENT_TIMESTAMP," +
                " ?, ?, ?, ?," +
                " ?,?,?," +
                " ?,?,?," +
                " ?,?,?)";

        final String sqlPublicMetrics =
                "INSERT INTO tweet_metrics (tweet_id, pull_tms," +
                " public_retweet_count, public_reply_count, public_like_count, public_quote_count)" +
                " VALUES (?,CURRENT_TIMESTAMP," +
                " ?, ?, ?, ?)";

        // If tweet has promotion stats, it also has authorized stats
        if (tweet.hasPromotedMetrics()) {
            sql = sqlWithAutorizedAndPromotion;
        }
        else if (tweet.hasOrganicMetrics() && tweet.hasNonPublicMetrics()) {
            sql = sqlAuthorizedMetrics;
        }
        else {
            sql = sqlPublicMetrics;
        }

        var stmt = conn.prepareStatement(sql);
        stmt.setString(1, tweet.getId());

        stmt.setBigDecimal(2, new BigDecimal(tweet.getPublicMetrics().getRetweetCount()));
        stmt.setBigDecimal(3, new BigDecimal(tweet.getPublicMetrics().getReplyCount()));
        stmt.setBigDecimal(4, new BigDecimal(tweet.getPublicMetrics().getLikeCount()));
        stmt.setBigDecimal(5, new BigDecimal(tweet.getPublicMetrics().getQuoteCount()));

        // As per Twitter Doc (https://developer.twitter.com/en/docs/twitter-api/metrics):
        // Non-public, organic, and promoted metrics are only available for Tweets that have been created
        // within the last 30 days.
        if (tweet.hasOrganicMetrics() && tweet.hasNonPublicMetrics()) {
            stmt.setBigDecimal(6, new BigDecimal(tweet.getNonPublicMetrics().getImpressionCount()));
            if (tweet.getNonPublicMetrics().hasURL()) {
                stmt.setBigDecimal(7, new BigDecimal(tweet.getNonPublicMetrics().getUrlLinkClicks()));
            }
            else { stmt.setNull(7, Types.NULL); }
            stmt.setBigDecimal(8, new BigDecimal(tweet.getNonPublicMetrics().getUserProfileClicks()));

            stmt.setBigDecimal(9, new BigDecimal(tweet.getOrganicMetrics().getImpressionCount()));
            if (tweet.getOrganicMetrics().hasURL()) {
                stmt.setBigDecimal(10, new BigDecimal(tweet.getOrganicMetrics().getUrlLinkClicks()));
            }
            else { stmt.setNull(10, Types.NULL); }
            stmt.setBigDecimal(11, new BigDecimal(tweet.getOrganicMetrics().getUserProfileClicks()));
            stmt.setBigDecimal(12, new BigDecimal(tweet.getOrganicMetrics().getRetweetCount()));
            stmt.setBigDecimal(13, new BigDecimal(tweet.getOrganicMetrics().getReplyCount()));
            stmt.setBigDecimal(14, new BigDecimal(tweet.getOrganicMetrics().getLikeCount()));

            // Promoted metrics are only available for promoted tweets.
            // Metrics can just be retrieved up to 30 days after tweet.
            if (tweet.hasPromotedMetrics()) {
                stmt.setBigDecimal(15, new BigDecimal(tweet.getPromotedMetrics().getImpressionCount()));
                if (tweet.getPromotedMetrics().hasURL()) {
                    stmt.setBigDecimal(16, new BigDecimal(tweet.getPromotedMetrics().getUrlLinkClicks()));
                } else {
                    stmt.setNull(16, Types.NULL);
                }
                stmt.setBigDecimal(17, new BigDecimal(tweet.getPromotedMetrics().getUserProfileClicks()));
                stmt.setBigDecimal(18, new BigDecimal(tweet.getPromotedMetrics().getRetweetCount()));
                stmt.setBigDecimal(19, new BigDecimal(tweet.getPromotedMetrics().getReplyCount()));
                stmt.setBigDecimal(20, new BigDecimal(tweet.getPromotedMetrics().getLikeCount()));
            }
        }

        stmt.execute();
    }

    private void storeSocialCredentials(SocialPlatform platforms, String userName, String apiKey, String apiKeySecret,
                                        String accesssToken, String accessTokenSecret)
            throws SQLException {
        var sql = "UPDATE platforms SET user_name=?, api_key=?, api_key_secret=?, access_token=?, access_token_secret=?" +
                  "   WHERE name=?";
        var stmt = conn.prepareStatement(sql);
        stmt.setString(1, userName);
        stmt.setString(2, apiKey);
        stmt.setString(3, apiKeySecret);
        stmt.setString(4, accesssToken);
        stmt.setString(5, accessTokenSecret);
        stmt.setString(6, SocialPlatform.TWITTER.getKey());
        stmt.executeUpdate();
    }

    /**
     * Gets a platform by its name.
     * @param name the name to get the platform for (case-sensitive).
     * @return a new {@link Platform} object containing the platform.
     * @throws SQLException database error during retrieval of the platform details.
     */
    public Platform getPlatform(String name) throws SQLException {
        var sql = "SELECT platform_id, name, user_id, user_name, api_key, api_key_secret," +
                  " access_token, access_token_secret, bearer_token" +
                  "   FROM platforms WHERE name = ?";
        var stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        var res = stmt.executeQuery();

        if (!res.next()) {
            throw new SQLException("Cannot find platform entry for name: " + name);

        }
        return new Platform(
                res.getInt("platform_id"),
                res.getString("name"),
                res.getString("user_id"),
                res.getString("user_name"),
                res.getString("api_key"),
                res.getString("api_key_secret"),
                res.getString("access_token"),
                res.getString("access_token_secret"),
                res.getString("bearer_token")
        );
    }

    /**
     * Stores Twitter user and its stats.
     *
     * @param user a @{@link User} object to persist.
     * @throws SQLException any database error persisting the user stats.
     */
    public void storeTwitterUser(User user) throws SQLException {
        var sql = "INSERT INTO twitter_user_metrics (user_id, user_name, pull_tms, followers, following, tweets, listedCount)" +
                  " VALUES (?, ?, ?, ?, ?, ?, ?)";
        var stmt = conn.prepareStatement(sql);
        stmt.setLong(1, user.userId().longValue());
        stmt.setString(2, user.userName());
        stmt.setObject(3, user.pull_tms());
        stmt.setInt(4, user.followers());
        stmt.setInt(5, user.following());
        stmt.setInt(6, user.tweets());
        stmt.setInt(7, user.listedCount());
        stmt.executeUpdate();
        conn.commit();
    }

    /**
     * Returns the next posts to publish.
     * @param forNextMinutes specifies for how many minutes in the future scheduled posts should be retrieved.
     * @return an array containing scheduled posts to be published.
     * @throws SQLException any database error while querying for schedule posts.
     */
    public ArrayList<ScheduledPost> getNextPosts(int forNextMinutes) throws SQLException {

        var entries = new ArrayList<ScheduledPost>();

        var sql = "SELECT s.schedule_id, s.post_id, sp.platform_id, s.schedule_tms" +
                  " FROM schedules s INNER JOIN schedules_platforms sp ON (s.schedule_id=sp.schedule_id)" +
                  "  WHERE s.schedule_tms >= CURRENT_TIMESTAMP(0)" +
                  "   AND s.schedule_tms < CURRENT_TIMESTAMP(0) + INTERVAL '" + forNextMinutes + " MINUTES'";
        var stmt = conn.prepareStatement(sql);
        //stmt.setString(1, forNextMinutes + " MINUTES");
        var result = stmt.executeQuery();

        while (result.next()) {
            entries.add(
                new ScheduledPost(
                    result.getBigDecimal(1).toBigInteger(),
                    result.getBigDecimal(2).toBigInteger(),
                    result.getInt(3),
                    result.getTimestamp(4).toLocalDateTime()
                )
            );
        }
        return entries;
    }

    /**
     * Retrieves platform per its Id.
     * @param platform_id the platform Id for which to retrieve the platform.
     * @return a new {@link Platform} object.
     * @throws SQLException any database error while retrieving the platform.
     */
    public Platform getPlatform(Integer platform_id) throws SQLException {
        var sql = "SELECT platform_id, name, user_id, user_name, api_key, api_key_secret," +
                  "   access_token, access_token_secret, bearer_token" +
                  " FROM platforms p " +
                  "  WHERE platform_id  = ?";

        var stmt = conn.prepareStatement(sql);
        stmt.setInt(1, platform_id);
        var res = stmt.executeQuery();

        if (!res.next()) {
            throw new SQLException("Cannot find platform entry for platform_id: " + platform_id);
        }

        return new Platform(
                res.getInt("platform_id"),
                res.getString("name"),
                res.getString("user_id"),
                res.getString("user_name"),
                res.getString("api_key"),
                res.getString("api_key_secret"),
                res.getString("access_token"),
                res.getString("access_token_secret"),
                res.getString("bearer_token")
        );
    }

    /**
     * Returns all platforms that are configured.
     * @return an array containing all {@link Platform} objects.
     * @throws SQLException any database error retrieving the database platforms.
     */
    public ArrayList<Platform> getAllPlatforms() throws SQLException {
        var sql = "SELECT platform_id, name, user_id, user_name, api_key, api_key_secret," +
                "   access_token, access_token_secret, bearer_token" +
                " FROM platforms p";

        var stmt = conn.prepareStatement(sql);
        var res = stmt.executeQuery();

        ArrayList<Platform> platforms = new ArrayList<>();

        while (res.next()) {
            platforms.add(
                    new Platform(
                            res.getInt("platform_id"),
                            res.getString("name"),
                            res.getString("user_id"),
                            res.getString("user_name"),
                            res.getString("api_key"),
                            res.getString("api_key_secret"),
                            res.getString("access_token"),
                            res.getString("access_token_secret"),
                            res.getString("bearer_token")
                    )
            );
        }

        return platforms;
    }

    public Publication getPublication(BigInteger postId, Integer platformId) throws SQLException {

        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        // Insert new publication
        // TODO: RETURNING is not supported for SQLite, find alternative.
        var sql = "INSERT INTO publications (post_id, platform_id, publication_tms)" +
                  " VALUES (?, ?, CURRENT_TIMESTAMP)" +
                  "  RETURNING publication_id, publication_tms";
        var stmt = conn.prepareStatement(sql);
        stmt.setBigDecimal(1, new BigDecimal(postId));
        stmt.setBigDecimal(2, new BigDecimal(platformId));
        var res = stmt.executeQuery();
        res.next();

        BigInteger publicationId = res.getBigDecimal("publication_id").toBigInteger();
        LocalDateTime publication_tms = res.getTimestamp("publication_tms").toLocalDateTime();

        res.close();
        stmt.close();

        sql = "SELECT p.text FROM posts p WHERE p.post_id = ?";

        stmt = conn.prepareStatement(sql);
        stmt.setBigDecimal(1, new BigDecimal(postId));
        res = stmt.executeQuery();

        if (!res.next()) {
            throw new SQLException("Cannot find post entry for post_id: " + postId);
        }

        String postText = res.getString("text");

        res.close();
        stmt.close();
        conn.commit();
        conn.setAutoCommit(autoCommit);

        return new Publication(publicationId, postId, platformId, postText, publication_tms, getMediaForPost(postId));
    }

    public List<Media> getMediaForPost(BigInteger postId) throws SQLException {
        var sql = "SELECT m.media_id, mt.mime_type, m.media" +
                  " FROM posts_media pm" +
                  "    INNER JOIN media m ON (pm.media_id=m.media_id)" +
                  "    INNER JOIN media_types mt ON (m.media_type_id=mt.media_type_id)" +
                  "  WHERE pm.post_id  = ?";

        var stmt = conn.prepareStatement(sql);
        stmt.setBigDecimal(1, new BigDecimal(postId));
        var res = stmt.executeQuery();

        List<Media> attachedMedia = new ArrayList<>();

        while (res.next()) {
            attachedMedia.add(
                    new Media(
                            res.getBigDecimal("media_id").toBigInteger(),
                            res.getString("mime_type"),
                            res.getBytes("media")
                    )
            );
        }
        return attachedMedia;
    }
}
