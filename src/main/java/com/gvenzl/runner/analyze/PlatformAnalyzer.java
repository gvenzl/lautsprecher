/*
 * Since: July 2022
 * Author: gvenzl
 * Name: PlatformAnalyzer.java
 * Description: Analyzes social media posts.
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

/**
 * This class analyzes the posts on Social media
 */
public abstract class PlatformAnalyzer implements Runnable {

    //TODO: The question is, should the analyzer just analyze per platform configured specifically,
    // i.e. one for Twitter, one for LinkedIn, etc., or not?
    // THere is no reason to only analyze posts that were done with Lautsprecher.
    // The analyzer could analyze all tweets, LinkedIn posts, etc. as they all can be retrieved.
    // But then the data model has to change, and the next question is, should there be a "tweet_metrics" table
    // dedicated to tweets and a "linkedin_metrics" table for LinkedIn, etc. or a generic one.
    // A generic one will be rather wide and will always have to be put into context but a platform specific
    // one mean that for any platform the data model has to be expanded with another table, otherwise with more columns.
    //

    private final Integer refreshCycleMinutes;

    public PlatformAnalyzer() {
        this(10);
    }

    public PlatformAnalyzer(Integer refreshCycleMinutes) {
        this.refreshCycleMinutes = refreshCycleMinutes;
    }

    public void run() {
        try {
            while (true) {
                analyze();
                //noinspection BusyWait
                Thread.sleep(refreshCycleMinutes*60*1000);
            }
        } catch (InterruptedException e) {
            System.err.println("PlatformAnalyzer got interrupted.");
            e.printStackTrace(System.err);
        }
    }

    protected abstract void analyze();
}
