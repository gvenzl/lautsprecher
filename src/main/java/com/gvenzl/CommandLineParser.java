/*
 * Since: March 2022
 * Author: gvenzl
 * Name: CommandLineParser.java
 * Description: Parses command line arguments.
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

package com.gvenzl;

public class CommandLineParser {

    private final static String PUBLISHER = "-publisher";
    private final static String ANALYZER = "-analyzer";
    private final static String CONFIG = "-config";

    private final static String CONFIG_PATH = "-path";

    private final static String DATABASE_TYPE = "-dbtype";
    private final static String DATABASE_HOST = "-dbhost";
    private final static String DATABASE_PORT = "-dbport";
    private final static String DATABASE_NAME = "-dbname";
    private final static String DATABASE_USER = "-dbuser";
    private final static String DATABASE_PASS = "-dbpass";

    private final static String TWITTER_API_KEY = "-twitterapikey";
    private final static String TWITTER_API_SECRET = "-twitterapikeysecret";
    private final static String TWITTER_ACCESS_TOKEN = "-twitteraccesstoken";
    private final static String TWITTER_ACCESS_TOKEN_SECRET = "-twitteraccesstokensecret";
    private final static String TWITTER_USER_NAME = "-twitterusername";

    private boolean publisher = false;
    private boolean analyzer = false;
    private boolean configuration = false;
    private String configPath = "";

    private String databaseType = "";
    private String databaseHost = "";
    private String databasePort = "";
    private String databaseName = "";
    private String databaseUser = "";
    private String databasePassword = "";

    private String twitterApiKey = "";
    private String twitterApiKeySecret = "";
    private String twitterAccessToken = "";
    private String twitterAccessTokenSecret = "";
    private String twitterUserName = "";

    public void parse(String[] args) {
        for (int i=0; i<args.length; i++) {
            switch (args[i]) {
                case PUBLISHER -> {
                    publisher = true;
                }
                case ANALYZER -> {
                    analyzer = true;
                }
                case CONFIG -> {
                    configuration = true;
                }
                case CONFIG_PATH -> {
                    configPath = args[++i];
                }
                case DATABASE_TYPE -> {
                    databaseType = args[++i];
                }
                case DATABASE_HOST -> {
                    databaseHost = args[++i];
                }
                case DATABASE_PORT -> {
                    databasePort = args[++i];
                }
                case DATABASE_NAME -> {
                    databaseName = args[++i];
                }
                case DATABASE_USER -> {
                    databaseUser = args[++i];
                }
                case DATABASE_PASS -> {
                    databasePassword = args[++i];
                }
                case TWITTER_API_KEY -> {
                    twitterApiKey = args[++i];
                }
                case TWITTER_API_SECRET -> {
                    twitterApiKeySecret = args[++i];
                }
                case TWITTER_ACCESS_TOKEN -> {
                    twitterAccessToken = args[++i];
                }
                case TWITTER_ACCESS_TOKEN_SECRET -> {
                    twitterAccessTokenSecret = args[++i];
                }
                case TWITTER_USER_NAME -> {
                    twitterUserName = args[++i];
                }
            }
        }
    }

    public void printHelp() {
        System.out.println("-config                       Stores configuration into configuration file.");
        System.out.println("    -path                     Path for configuration file (default $HOME).");
        System.out.println();
        System.out.println("    -dbtype                   Database type [sqlite, postgresql].");
        System.out.println("    -dbhost                   Database hostname.");
        System.out.println("    -dbport                   Database port.");
        System.out.println("    -dbname                   Database name");
        System.out.println("    -dbuser                   Database user.");
        System.out.println("    -dbpass                   Database user password.");
        System.out.println();
        System.out.println("    -twitterusername          Twitter user name (Twitter handle).");
        System.out.println("    -twitterapikey            Twitter API key.");
        System.out.println("    -twitterapikeysecret      Twitter API key secret.");
        System.out.println("    -twitteraccesstoken       Twitter Access token");
        System.out.println("    -twitteraccesstokensecret Twitter Access token secret.");
    }

    public boolean isPublisher() { return publisher; }

    public boolean isAnalyzer() { return analyzer; }

    public boolean isConfiguration() {
        return configuration;
    }

    public String getConfigPath() {
        return configPath;
    }

    public String getDatabaseType() {
        return databaseType;
    }

    public String getDatabaseHost() {
        return databaseHost;
    }

    public String getDatabasePort() {
        return databasePort;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public String getDatabaseUser() {
        return databaseUser;
    }

    public String getDatabasePassword() {
        return databasePassword;
    }

    public String getTwitterApiKey() {
        return twitterApiKey;
    }

    public String getTwitterApiKeySecret() {
        return twitterApiKeySecret;
    }

    public String getTwitterAccessToken() {
        return twitterAccessToken;
    }

    public String getTwitterAccessTokenSecret() {
        return twitterAccessTokenSecret;
    }

    public String getTwitterUserName() {
        return twitterUserName;
    }

}
