/*
 * Since: March 2022
 * Author: gvenzl
 * Name: Config.java
 * Description: Reads and writes configuration files.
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

package com.gvenzl.config;

import com.gvenzl.Constants;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public final class Config {

    private static Config INSTANCE;

    private static final Properties props = new Properties();
    private static File configFile = null;

    private Config(String path) throws ConfigIOException {
        if (path.isEmpty()) {
            path = System.getProperty("user.home");
        }
        configFile = new File(String.format("%s/%s/%s", path, Constants.CONFIG_DIRECTORY, Constants.CONFIG_FILE_NAME));

        // lautsprecher directory doesn't exist
        if (!configFile.getParentFile().exists()) {

            // Create lautsprecher home directory
            if (!configFile.getParentFile().mkdir()) {
                throw new ConfigIOException(new ConfigCannotBeCreatedException(String.format("Cannot create '%s' directory.", path)));
            }

            // If config file doesn't exist
            if (!configFile.exists()) {
                try {
                    // Create config file or throw error
                    if (!configFile.createNewFile()) {
                        throw new ConfigIOException(new ConfigCannotBeCreatedException(String.format("Cannot create '%s/%s' file.", path, Constants.CONFIG_FILE_NAME)));
                    }
                }
                catch (IOException e) {
                    throw new ConfigIOException(e);
                }
            }
            else {
                try {
                    loadConfig();
                }
                catch (IOException e) {
                    throw new ConfigIOException(new ConfigCannotBeOpenedException(e));
                }
            }
        }
    }

    public static Config getInstance() throws ConfigIOException {
        if(INSTANCE == null) {
            INSTANCE = new Config("");
        }
        return INSTANCE;
    }

    public static synchronized Config getInstance(String path) throws ConfigIOException {

        if(INSTANCE == null) {
            INSTANCE = new Config(path);
        }

        return INSTANCE;
    }

    public String getDatabaseType() {
        return (String) props.get(ConfigKeys.DATABASE_TYPE.toString());
    }

    public void setDatabaseType(String dbtype) {
        props.setProperty(ConfigKeys.DATABASE_TYPE.toString(), dbtype);
    }

    public String getDatabaseHost() {
        return (String) props.get(ConfigKeys.DATABASE_HOST.toString());
    }

    public void setDatabaseHost(String dbhost) {
        props.put(ConfigKeys.DATABASE_HOST.toString(), dbhost);
    }

    public String getDatabasePort() {
        return (String) props.get(ConfigKeys.DATABASE_PORT.toString());
    }

    public void setDatabasePort(String dbport) {
        props.put(ConfigKeys.DATABASE_PORT.toString(), dbport);
    }

    public String getDatabaseName() {
        return (String) props.get(ConfigKeys.DATABASE_NAME.toString());
    }

    public void setDatabaseName(String dbname) {
        props.put(ConfigKeys.DATABASE_NAME.toString(), dbname);
    }

    public String getDatabaseUser() {
        return (String) props.get(ConfigKeys.DATABASE_USER.toString());
    }

    public void setDatabaseUser(String dbuser) {
        props.put(ConfigKeys.DATABASE_USER.toString(), dbuser);
    }

    public String getDatabasePassword() {
        return (String) props.get(ConfigKeys.DATABASE_PASSWORD.toString());
    }

    public void setDatabasePassword(String dbpassword) {
        props.put(ConfigKeys.DATABASE_PASSWORD.toString(), dbpassword);
    }

    public void storeConfig() {
        try {
            props.store(new FileOutputStream(configFile), null);
        } catch (IOException e) {
            e.printStackTrace(System.out);
        }
    }

    public String getConfigDirectory() {
        return configFile.getParentFile().getPath();
    }

    public void loadConfig() throws IOException {
        props.load(new FileInputStream(configFile));
    }
}
