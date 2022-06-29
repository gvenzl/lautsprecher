/*
 * Since: March 2022
 * Author: gvenzl
 * Name: Repository.java
 * Description: The Repository interacts with the database.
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

package com.gvenzl.database;

import com.gvenzl.social.SocialPlatform;
import com.gvenzl.social.twitter.User;

import java.sql.Connection;
import java.sql.SQLException;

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

    public void storeTwitterCredentials(String userId, String apiKey, String apiKeySecret,
                                        String accessToken, String accessTokenSecret)
            throws SQLException {
        storeSocialCredentials(SocialPlatform.TWITTER, userId, apiKey, apiKeySecret, accessToken, accessTokenSecret);
    }

    public void storeTwitterBearerToken(String bearerToken) throws SQLException {
        var stmt =
                conn.prepareStatement("UPDATE platforms SET bearer_token=? WHERE name=?");
        stmt.setString(1, bearerToken);
        stmt.setString(2, SocialPlatform.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    private void storeSocialCredentials(SocialPlatform platforms, String userId, String apiKey, String apiKeySecret,
                                        String accesssToken, String accessTokenSecret)
            throws SQLException {
        var stmt =
                conn.prepareStatement(
                        "UPDATE platforms SET user_id=?, api_key=?, api_secret_key=?, access_token=?, access_token_secret=?" +
                                " WHERE name=?");
        stmt.setString(1, userId);
        stmt.setString(2, apiKey);
        stmt.setString(3, apiKeySecret);
        stmt.setString(4, accesssToken);
        stmt.setString(5, accessTokenSecret);
        stmt.setString(6, SocialPlatform.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    public Platforms getPlatform(String name) throws SQLException {
        var sql = "SELECT platform_id, name, user_id, api_key, api_secret_key," +
                " access_token, access_token_secret, bearer_token" +
                "   FROM platforms WHERE name = ?";
        var stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        var res = stmt.executeQuery();
        res.next();
        return new Platforms(
                res.getInt("platform_id"),
                res.getString("name"),
                res.getString("user_id"),
                res.getString("api_key"),
                res.getString("api_secret_key"),
                res.getString("access_token"),
                res.getString("access_token_secret"),
                res.getString("bearer_token"));
    }

    /**
     * Stores Twitter user and statds.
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
}
