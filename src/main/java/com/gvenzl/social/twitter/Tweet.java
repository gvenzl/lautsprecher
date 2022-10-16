/*
 * Since: April 2022
 * Author: gvenzl
 * Name: Tweet.java
 * Description: Represents a Twitter Tweet object.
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

package com.gvenzl.social.twitter;

import java.time.OffsetDateTime;

public class Tweet {

    private String id;
    private String text;
    private String authorId;
    private OffsetDateTime createdAt;
    private boolean isRetweet = false;

    private final PublicMetrics publicMetrics;
    private NonPublicMetrics nonPublicMetrics;
    private boolean hasNonPublicMetrics = false;
    private OrganicMetrics organicMetrics;
    private boolean hasOrganicMetrics = false;
    private PromotedMetrics promotedMetrics;
    private boolean hasPromotedMetrics = false;

    public Tweet() {
        publicMetrics = new PublicMetrics();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRetweet() {
        return isRetweet;
    }

    public void isRetweet(boolean isRetweet) {
        this.isRetweet = isRetweet;
    }

    public NonPublicMetrics addNonPublicMetrics() {
        nonPublicMetrics = new NonPublicMetrics();
        hasNonPublicMetrics = true;
        return nonPublicMetrics;
    }

    public boolean hasNonPublicMetrics() { return hasNonPublicMetrics; }

    public OrganicMetrics addOrganicMetrics() {
        organicMetrics = new OrganicMetrics();
        hasOrganicMetrics = true;
        return organicMetrics;
    }

    public boolean hasOrganicMetrics() { return hasOrganicMetrics; }

    public PromotedMetrics addPromotedMetrics() {
        promotedMetrics = new PromotedMetrics();
        hasOrganicMetrics = true;
        return promotedMetrics;
    }

    public boolean hasPromotedMetrics() { return hasPromotedMetrics; }

    public class PublicMetrics {
        Integer retweetCount;
        Integer replyCount;
        Integer likeCount;
        Integer quoteCount;

        public Integer getRetweetCount() {
            return retweetCount;
        }

        public void setRetweetCount(Integer retweetCount) {
            this.retweetCount = retweetCount;
        }

        public Integer getReplyCount() {
            return replyCount;
        }

        public void setReplyCount(Integer replyCount) {
            this.replyCount = replyCount;
        }

        public Integer getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(Integer likeCount) {
            this.likeCount = likeCount;
        }

        public Integer getQuoteCount() {
            return quoteCount;
        }

        public void setQuoteCount(Integer quoteCount) {
            this.quoteCount = quoteCount;
        }

    }

    public class NonPublicMetrics {

        private Integer impressionCount;
        private Integer urlLinkClicks;
        private Integer userProfileClicks;
        boolean hasURL = false;

        public Integer getImpressionCount() {
            return impressionCount;
        }

        public void setImpressionCount(Integer impressionCount) {
            this.impressionCount = impressionCount;
        }

        public Integer getUrlLinkClicks() {
            return urlLinkClicks;
        }

        public void setUrlLinkClicks(Integer urlLinkClicks) {
            this.hasURL = true;
            this.urlLinkClicks = urlLinkClicks;
        }

        public Integer getUserProfileClicks() {
            return userProfileClicks;
        }

        public void setUserProfileClicks(Integer userProfileClicks) {
            this.userProfileClicks = userProfileClicks;
        }

        public boolean hasURL()  { return hasURL; }

    }

    public class OrganicMetrics {

        private Integer impressionCount;
        private Integer likeCount;
        private Integer replyCount;
        private Integer retweetCount;
        private Integer urlLinkClicks;
        private Integer userProfileClicks;
        boolean hasURL = false;

        public Integer getImpressionCount() {
            return impressionCount;
        }

        public void setImpressionCount(Integer impressionCount) {
            this.impressionCount = impressionCount;
        }

        public Integer getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(Integer likeCount) {
            this.likeCount = likeCount;
        }

        public Integer getReplyCount() {
            return replyCount;
        }

        public void setReplyCount(Integer replyCount) {
            this.replyCount = replyCount;
        }

        public Integer getRetweetCount() {
            return retweetCount;
        }

        public void setRetweetCount(Integer retweetCount) {
            this.retweetCount = retweetCount;
        }

        public Integer getUrlLinkClicks() {
            return urlLinkClicks;
        }

        public void setUrlLinkClicks(Integer urlLinkClicks) {
            this.hasURL = true;
            this.urlLinkClicks = urlLinkClicks;
        }

        public Integer getUserProfileClicks() {
            return userProfileClicks;
        }

        public void setUserProfileClicks(Integer userProfileClicks) {
            this.userProfileClicks = userProfileClicks;
        }

        public boolean hasURL() { return hasURL; }
    }

    public class PromotedMetrics {

        private Integer impressionCount;
        private Integer likeCount;
        private Integer replyCount;
        private Integer retweetCount;
        private Integer urlLinkClicks;
        private Integer userProfileClicks;
        boolean hasURL = false;

        public Integer getImpressionCount() {
            return impressionCount;
        }

        public void setImpressionCount(Integer impressionCount) {
            this.impressionCount = impressionCount;
        }

        public Integer getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(Integer likeCount) {
            this.likeCount = likeCount;
        }

        public Integer getReplyCount() {
            return replyCount;
        }

        public void setReplyCount(Integer replyCount) {
            this.replyCount = replyCount;
        }

        public Integer getRetweetCount() {
            return retweetCount;
        }

        public void setRetweetCount(Integer retweetCount) {
            this.retweetCount = retweetCount;
        }

        public Integer getUrlLinkClicks() {
            return urlLinkClicks;
        }

        public void setUrlLinkClicks(Integer urlLinkClicks) {
            this.hasURL = true;
            this.urlLinkClicks = urlLinkClicks;
        }

        public Integer getUserProfileClicks() {
            return userProfileClicks;
        }

        public void setUserProfileClicks(Integer userProfileClicks) {
            this.userProfileClicks = userProfileClicks;
        }

        public boolean hasURL() { return this.hasURL; }
    }

    public NonPublicMetrics getNonPublicMetrics() {
        return nonPublicMetrics;
    };

    public OrganicMetrics getOrganicMetrics() {
        return organicMetrics;
    }

    public PromotedMetrics getPromotedMetrics() {
        return promotedMetrics;
    }
    public PublicMetrics getPublicMetrics() {
        return publicMetrics;
    }

}
