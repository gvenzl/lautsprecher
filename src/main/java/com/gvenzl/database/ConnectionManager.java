/*
 * Since: June 2022
 * Author: gvenzl
 * Name: ConnectionManager.java
 * Description: The ConnectionManager provides connections to the repository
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

import com.gvenzl.Constants;
import com.gvenzl.config.Config;
import com.gvenzl.config.ConfigIOException;

import java.sql.Connection;
import java.sql.SQLException;

public interface ConnectionManager {

    Connection getConnection();
    boolean doesDataModelExist() throws SQLException;

    static ConnectionManager getConnectionManager() throws SQLException, ConfigIOException {
        return getConnectionManager(Config.getInstance().getDatabaseType());
    }

    static ConnectionManager getConnectionManager(String dbType) throws SQLException {
        return getConnectionManager(DbType.valueOf(dbType));
    }

    static ConnectionManager getConnectionManager(DbType dbType) throws SQLException {
        if (DbType.SQLITE == dbType) {
            return new SQLiteConnectionManager(Constants.DATABASE_NAME);
        }
        else if (DbType.POSTGRESQL == dbType) {
            return new PostgreSQLConnectionManager(Constants.DATABASE_NAME);
        }
        else {
            return null;
        }
    }
}
