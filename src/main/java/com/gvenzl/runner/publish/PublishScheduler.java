/*
 * Since: July 2022
 * Author: gvenzl
 * Name: PublishScheduler.java
 * Description: Schedules posts to be published on Social Media.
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
import com.gvenzl.database.repository.records.ScheduledPost;

import java.sql.SQLException;
import java.util.concurrent.LinkedBlockingQueue;

public class PublishScheduler {

    private static final int SLEEP_MINUTES = 1;
    private final Repository repo;
    private final LinkedBlockingQueue<ScheduledPost> scheduledPosts;
    private final Thread publisher;


    public PublishScheduler() throws ConfigIOException, SQLException {
        repo = new Repository(ConnectionManager.getConnectionManager().getConnection());
        scheduledPosts = new LinkedBlockingQueue<>();
        publisher = new Thread(new Publisher(scheduledPosts));
    }

    public void run() {

        // Start publisher
        publisher.start();

        try {
            //noinspection InfiniteLoopStatement
            while (true) {
                schedulePosts();
                //noinspection BusyWait
                Thread.sleep(SLEEP_MINUTES * 60 * 1000);
            }
        } catch (InterruptedException e) {
            System.out.println("PublishScheduler interrupted, exiting.");
        } finally {
            publisher.interrupt();
        }
    }

    private void schedulePosts() {
        try {

            // Scheduled posts for particular time
            for (ScheduledPost post : repo.getNextPosts(SLEEP_MINUTES)) {
                scheduledPosts.put(post);
            }

            // Schedule posts based on interval publishing
//            for (ScheduledPost post: repo.getIntervalPosts()) {
//
//            }

        } catch (SQLException e) {
            System.err.println("Error getting next posts.");
            e.printStackTrace(System.err);
        } catch (InterruptedException e) {
            System.err.println("Error scheduling next post");
            e.printStackTrace(System.err);
        }
    }
}
