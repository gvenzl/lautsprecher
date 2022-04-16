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

import java.sql.Connection;
import java.sql.SQLException;

public abstract class Database {

    protected Connection conn;

    public abstract void openConnection(String username, String password, String host, String port, String dbname) throws SQLException;

    public void storeTwitterCredentials(String userId, String apiKey, String apiKeySecret) throws SQLException {
        storeSocialCredentials(SocialPlatforms.TWITTER, userId, apiKey, apiKeySecret);
    }

    public void storeTwitterBearerToken(String bearerToken) throws SQLException {
        var stmt = conn.prepareStatement("UPDATE platforms SET bearer_token=? WHERE name=?");
        stmt.setString(1, bearerToken);
        stmt.setString(2, SocialPlatforms.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    private void storeSocialCredentials(SocialPlatforms platforms, String userId, String apiKey, String apiKeySecret) throws SQLException {
        var stmt = conn.prepareStatement("UPDATE platforms SET user_id=?, api_key=?, api_secret_key=? WHERE name=?");
        stmt.setString(1, userId);
        stmt.setString(2, apiKey);
        stmt.setString(3, apiKeySecret);
        stmt.setString(4, SocialPlatforms.TWITTER.getKey());
        stmt.executeUpdate();
        conn.commit();
    }

    public Platforms getPlatform(String name) throws SQLException {
        String sql = "SELECT platform_id, name, user_id, api_key, api_secret_key, bearer_token" +
                " FROM platforms WHERE name = ?";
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
                res.getString("bearer_token"));
    }

    abstract boolean doesDataModelExist() throws SQLException;

    abstract void createDataModel() throws SQLException;
}
