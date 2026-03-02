/*
 * Since: October 2022
 * Author: gvenzl
 * Name: Analyzer.java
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

package com.gvenzl.runner.analyze;

import com.gvenzl.config.ConfigIOException;
import com.gvenzl.database.ConnectionManager;
import com.gvenzl.database.repository.Repository;
import com.gvenzl.database.repository.records.Platform;
import com.gvenzl.social.SocialPlatform;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Objects;

public class Analyzer {

    private final ArrayList<Thread> analyzerThreads = new ArrayList<>();

    public Analyzer() throws ConfigIOException, SQLException {
        for (Platform platform : new Repository(ConnectionManager.getConnectionManager().getConnection()).getAllPlatforms()) {
            if (Objects.equals(platform.name(), SocialPlatform.TWITTER.getKey())) {
                analyzerThreads.add(new Thread(new TwitterAnalyzer()));
            }
        }


    }
    public void run() {
        for (Thread th : analyzerThreads) {
            th.start();
        }

    }
}
