/*
 * Since: July 2022
 * Author: gvenzl
 * Name: Publisher.java
 * Description: The publisher publishes posts on Social Media.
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

package com.gvenzl.runner.publish;

import com.gvenzl.config.ConfigIOException;
import com.gvenzl.database.ConnectionManager;
import com.gvenzl.database.repository.Repository;
import com.gvenzl.database.repository.records.Platform;
import com.gvenzl.database.repository.records.Publication;
import com.gvenzl.database.repository.records.ScheduledPost;
import com.gvenzl.social.SocialPlatform;
import com.gvenzl.social.twitter.Tweet;
import com.gvenzl.social.twitter.TwitterClient;
import com.gvenzl.social.twitter.media.Media;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.LinkedBlockingQueue;

public class Publisher implements Runnable {

    private final LinkedBlockingQueue<ScheduledPost> scheduledPosts;
    private final Repository repo;
    private TwitterClient twitterClient = null;

    public Publisher(LinkedBlockingQueue<ScheduledPost> scheduledPosts)
            throws ConfigIOException, SQLException {
        this.scheduledPosts = scheduledPosts;
        repo = new Repository(ConnectionManager.getConnectionManager().getConnection());
    }

    @Override
    public void run() {

        try {
            while (true) {
                // This will block if no item is available to publish
                var post = scheduledPosts.take();

                //repo.getPostDetails(post.postId())

                try {
                    // Retrieve actual post incl media.
                    Platform platform = repo.getPlatform(post.platformId());
                    Publication pub = repo.getPublication(post.postId(), platform.platformId());

                    // Post needs to go onto Twitter
                    if (platform.name().equalsIgnoreCase(SocialPlatform.TWITTER.toString())) {
                        tweetPublication(pub);
                    }
                    else if (platform.name().equalsIgnoreCase(SocialPlatform.LINKEDIN.toString())) {
                        // Post on LinkedIn
                    }

                } catch (SQLException e) {
                    System.err.println("Database error.");
                    e.printStackTrace(System.err);
                }
            }
        } catch (InterruptedException e) {
            System.err.println("Publisher got interrupted.");
            e.printStackTrace(System.err);
        }
    }

    private void tweetPublication(Publication pub) throws SQLException, InterruptedException {

        // If we have no twitter client yet, get it.
        if (null == twitterClient) {
            Platform platform = repo.getPlatform(pub.platformId());
            try {
                twitterClient = new TwitterClient(
                        platform.apiKey(),
                        platform.apiKeySecret(),
                        platform.accessToken(),
                        platform.accessTokenSecret());
            } catch (IOException e) {
                System.err.println("Error establishing connection to Twitter.");
                e.printStackTrace(System.err);
            }
        }

        Tweet tweet = null;

        if (!pub.attachedMedia().isEmpty()) {
            ArrayList<Media> media = new ArrayList<>(4);

            for (com.gvenzl.database.repository.records.Media m : pub.attachedMedia()) {
                media.add(new Media(m.content(), m.mimeType(), twitterClient.getMediaCategoryFromMimeType(m.mimeType())));
            }

            try {
                tweet = twitterClient.postTweetWithMedia(pub.text(), media);
            } catch (IOException e) {
                System.err.println("Error publishing tweet to Twitter.");
                e.printStackTrace(System.err);
            }
        }
        else {
            try {
                tweet = twitterClient.postTweet(pub.text());
            } catch (IOException e) {
                System.err.println("Error publishing tweet to Twitter.");
                e.printStackTrace(System.err);
            }
        }

        // If tweet publishing didn't fail, store the tweet
        if (null != tweet) {
            repo.storeTweet(pub.publicationId(), tweet);
        }
    }
}
