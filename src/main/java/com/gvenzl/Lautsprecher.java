/*
 * Since: February 2022
 * Author: gvenzl
 * Name: Lautsprecher.java
 * Description: Main entry point for Lautsprecher.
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

import com.gvenzl.config.Config;
import com.gvenzl.config.ConfigIOException;
import com.gvenzl.database.ConnectionManager;
import com.gvenzl.database.repository.Repository;
import com.gvenzl.database.repository.records.Platform;
import com.gvenzl.runner.analyze.Analyzer;
import com.gvenzl.runner.publish.PublishScheduler;
import com.gvenzl.social.SocialPlatform;
import com.gvenzl.social.twitter.TwitterClient;

import java.sql.SQLException;
import java.util.ArrayList;

public class Lautsprecher {

    public static void main(String[] args) throws Exception {


//        CommandLineParser parser = parseCommandLineArgs(args);
//        runMode(parser);


        Repository repo = new Repository(ConnectionManager.getConnectionManager().getConnection());

        Platform twitterRecord = repo.getPlatform(SocialPlatform.TWITTER.getKey());
        TwitterClient twitterClient = new TwitterClient(twitterRecord.apiKey(), twitterRecord.apiKeySecret(),
                twitterRecord.accessToken(), twitterRecord.accessTokenSecret());

        ArrayList<String> tweets = twitterClient.getTweetIds("geraldvenzl", 500);
//        repo.storeTweetMetrics(tweet);
    }

    private static void storeConfig(CommandLineParser parser) throws ConfigIOException {
        Config config = Config.getInstance(parser.getConfigPath());
        config.setDatabaseType(parser.getDatabaseType());
        config.setDatabaseHost(parser.getDatabaseHost());
        config.setDatabasePort(parser.getDatabasePort());
        config.setDatabaseName(parser.getDatabaseName());
        config.setDatabaseUser(parser.getDatabaseUser());
        config.setDatabasePassword(parser.getDatabasePassword());
        config.storeConfig();
    }

    private static void storeSocialMediaDetails(CommandLineParser parser) {
        try {
            ConnectionManager dbConnManager = ConnectionManager.getConnectionManager(parser.getDatabaseType());
            if (null == dbConnManager) {
                System.out.printf("Database configuration %s invalid.%n", parser.getDatabaseType());
                System.exit(1);
            }

            Repository repo = new Repository(dbConnManager.getConnection());
            repo.storeTwitterCredentials(parser.getTwitterUserName(),
                    parser.getTwitterApiKey(), parser.getTwitterApiKeySecret(),
                    parser.getTwitterAccessToken(), parser.getTwitterAccessTokenSecret());
        } catch (SQLException e) {
            System.out.println("Error storing social media credentials into database.");
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static CommandLineParser parseCommandLineArgs(String[] args) {
        CommandLineParser parser = new CommandLineParser();
        parser.parse(args);
        return parser;
    }

    private static void runMode(CommandLineParser parser) {
        if (parser.isConfiguration()) {
            try {
                System.out.println("Storing configuration information.");
                storeConfig(parser);
                System.out.println("Storing social media credentials into the database.");
                storeSocialMediaDetails(parser);
                System.out.println("Lautsprecher successfully configured.");
            } catch (ConfigIOException e) {
                System.err.println("Error storing configuration.");
                e.printStackTrace(System.err);
                System.exit(1);
            }
        }
        else if (parser.isPublisher()) {

            System.out.println("Initializing publisher.");
            try {
                new PublishScheduler().run();
            } catch (ConfigIOException e) {
                System.err.println("Error opening configuration.");
                e.printStackTrace(System.err);
            } catch (SQLException e) {
                System.err.println("Database error");
                e.printStackTrace(System.err);
            }
        }
        else if (parser.isAnalyzer()) {
            System.out.println("Initializing analyzer.");
            new Analyzer().run();
        }
    }
}
