/*
 * Since: June 2022
 * Author: gvenzl
 * Name: SQLiteConnectionManager.java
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

package com.gvenzl.database;

import com.gvenzl.config.Config;
import com.gvenzl.config.ConfigIOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteConnectionManager implements ConnectionManager {

    private final Connection conn;

    /**
     * Instantiates a new SQLiteConnectionManager object.
     * @param dbName the name of the database that should be opened.
     * @throws SQLException if an error occurs during connection establishment.
     */
    public SQLiteConnectionManager(String dbName) throws SQLException {
        try {
            conn = DriverManager.getConnection(
                    String.format("jdbc:sqlite:%s/%s.db",
                            Config.getInstance().getConfigDirectory(),
                            dbName
                    )
            );
            conn.setAutoCommit(false);
        }
        catch (ConfigIOException e) {
            e.printStackTrace(System.err);
            throw new SQLException("Cannot retrieve configuration.");
        }
    }

    @Override
    public Connection getConnection() {
        return conn;
    }

    @Override
    public boolean doesDataModelExist() throws SQLException {
        boolean dmExists = false;
        final String TABLE_NAME = "platforms";
        var stmt = conn.prepareStatement("SELECT name FROM sqlite_master WHERE type='table' AND name=?");
        stmt.setString(1, TABLE_NAME);
        var res = stmt.executeQuery();
        if (res.next()) {
            dmExists = TABLE_NAME.equals(res.getString(1));
        }
        return dmExists;
    }
}
