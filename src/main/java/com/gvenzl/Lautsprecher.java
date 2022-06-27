/*
 * Since: February 2022
 * Author: gvenzl
 * Name: Lautsprecher.java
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

package com.gvenzl;

import com.gvenzl.config.Config;
import com.gvenzl.config.ConfigCannotBeCreatedException;
import com.gvenzl.database.Database;
import com.gvenzl.database.DbType;
import com.gvenzl.database.Platforms;
import com.gvenzl.database.Sqlite;
import com.gvenzl.social.SocialPlatform;
import com.gvenzl.social.twitter.Tweet;
import com.gvenzl.social.twitter.TwitterClient;
import com.gvenzl.social.twitter.media.Media;
import com.gvenzl.social.twitter.media.MediaCategory;
import com.gvenzl.social.twitter.stats.user.UserStats;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class Lautsprecher {

    public static void main(String[] args) throws Exception {

        CommandLineParser parser = new CommandLineParser();
        parser.parse(args);

        if (parser.hasConfiguration()) {
            try {
                createConfig(parser);
            } catch (ConfigCannotBeCreatedException | IOException e) {
                e.printStackTrace(System.err);
                System.exit(1);
            }

            // SQLite database
            if (Config.getInstance().getDatabaseType().equalsIgnoreCase(DbType.SQLITE.toString())) {
                Database db = Sqlite.getInstance();
                db.openConnection("", "", "", "", Constants.DATABASE_NAME);
                db.storeTwitterCredentials(parser.getTwitterUserId(),
                        parser.getTwitterApiKey(), parser.getTwitterApiKeySecret(),
                        parser.getTwitterAccessToken(), parser.getTwitterAccessTokenSecret());
            }
        }

        Platforms twitterRecord = Sqlite.getInstance().getPlatform(SocialPlatform.TWITTER.getKey());
        TwitterClient twitterClient = new TwitterClient(twitterRecord.apiKey(), twitterRecord.apiSecret(),
                twitterRecord.accessToken(), twitterRecord.accessTokenSecret());

        if (!twitterRecord.bearerToken().equals(twitterClient.getBearerToken())) {
            Sqlite.getInstance().storeTwitterBearerToken(twitterClient.getBearerToken());
        }

        UserStats userStats = twitterClient.getUserStats("geraldvenzl");
        Tweet tweet;
        //Tweet tweet = twitterClient.getTweet("1515043888028815360");
        //tweet = twitterClient.getTweet("1531879051807236096");
        // Tweet tweet = twitterClient.postTweet("And we are back!");
        Database db = Sqlite.getInstance();
        db.storeTwitterUserStats(userStats);

        File file = new File("/Users/geraldvenzl/Downloads/Austria for English Speakers.jpeg");
        byte[] fileContent = Files.readAllBytes(file.toPath());

        Media media = twitterClient.uploadMedia(fileContent, "image/jpeg", MediaCategory.TWEET_IMAGE);
        twitterClient.postTweet("Austria for English Speakers", new Media[] { media });
    }

    private static void createConfig(CommandLineParser parser) throws ConfigCannotBeCreatedException, IOException {
        Config config = Config.getInstance(parser.getConfigPath());
        config.setDatabaseType(parser.getDatabaseType());
        config.setDatabaseHost(parser.getDatabaseHost());
        config.setDatabasePort(parser.getDatabasePort());
        config.setDatabaseName(parser.getDatabaseName());
        config.setDatabaseUser(parser.getDatabaseUser());
        config.setDatabasePassword(parser.getDatabasePassword());
        config.storeConfig();
    }
}
