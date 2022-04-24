/*
 * Since: March 2022
 * Author: gvenzl
 * Name: Database.java
 * Description: The Database interacts with the database.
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

import com.gvenzl.social.SocialPlatforms;
import com.gvenzl.social.twitter.stats.user.UserStats;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class Database {

    protected Connection conn;

    public abstract void openConnection(String username, String password, String host, String port, String dbname) throws SQLException;

    public void storeTwitterCredentials(String userId, String apiKey, String apiKeySecret,
                                        String accessToken, String accessTokenSecret) throws SQLException {
        storeSocialCredentials(SocialPlatforms.TWITTER, userId, apiKey, apiKeySecret, accessToken, accessTokenSecret);
    }

    public void storeTwitterBearerToken(String bearerToken) throws SQLException {
        var stmt =
                conn.prepareStatement("UPDATE platforms SET bearer_token=? WHERE name=?");
        stmt.setString(1, bearerToken);
        stmt.setString(2, SocialPlatforms.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    private void storeSocialCredentials(SocialPlatforms platforms, String userId, String apiKey, String apiKeySecret,
                                        String accesssToken, String accessTokenSecret) throws SQLException {
        var stmt =
                conn.prepareStatement(
                        "UPDATE platforms SET user_id=?, api_key=?, api_secret_key=?, access_token=?, access_token_secret=?" +
                                " WHERE name=?");
        stmt.setString(1, userId);
        stmt.setString(2, apiKey);
        stmt.setString(3, apiKeySecret);
        stmt.setString(4, accesssToken);
        stmt.setString(5, accessTokenSecret);
        stmt.setString(6, SocialPlatforms.TWITTER.getKey());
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

    public void storeTwitterUserStats(UserStats userStats) throws SQLException {
        var sql = "INSERT INTO twitter_user_metrics (user_id, user_name, pull_tms, followers, following, tweets, listedCount)" +
                        " VALUES (?, ?, ?, ?, ?, ?, ?)";
        var stmt = conn.prepareStatement(sql);
        stmt.setLong(1, userStats.userId().longValue());
        stmt.setString(2, userStats.userName());
        stmt.setObject(3, userStats.pull_tms());
        stmt.setInt(4, userStats.followers());
        stmt.setInt(5, userStats.following());
        stmt.setInt(6, userStats.tweets());
        stmt.setInt(7, userStats.listedCount());
        stmt.executeUpdate();
        conn.commit();
    }

    abstract boolean doesDataModelExist() throws SQLException;

    abstract void createDataModel() throws SQLException;
}
