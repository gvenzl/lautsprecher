/*
 * Since: February 2022
 * Author: gvenzl
 * Name: TwitterClient.java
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

package com.gvenzl.social.twitter;

import com.gvenzl.oauth.SimpleOAuth1;
import com.gvenzl.oauth.SimpleOAuth2;
import com.gvenzl.rest.RESTClient;
import com.gvenzl.social.twitter.media.Media;
import com.gvenzl.social.twitter.media.MediaCategory;
import com.gvenzl.utils.StringSplitter;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class TwitterClient {

    private final RESTClient client;
    private final SimpleOAuth1 oAuth1;
    private final SimpleOAuth2 oAuth2;

    /**
     * Creates a new Twitter Client.
     * @param consumerKey the consumer/API key.
     * @param consumerKeySecret the consumer/API key secret.
     * @param accessToken the access token.
     * @param accessTokenSecret the access token secret.
     * @throws IOException if the OAuth2 bearer token cannot be retrieved.
     * @throws InterruptedException if the bearer token retrieval is interrupted.
     */
    public TwitterClient(String consumerKey, String consumerKeySecret, String accessToken, String accessTokenSecret)
            throws IOException, InterruptedException {

        client = new RESTClient();

        oAuth1 = new SimpleOAuth1(consumerKey, consumerKeySecret, accessToken, accessTokenSecret);
        oAuth2 = new SimpleOAuth2(consumerKey, consumerKeySecret, "https://api.twitter.com/oauth2/token");
    }

    /**
     * Return the OAuth2 bearer token.
     * @return the bearer token.
     */
    public String getBearerToken() {
        return oAuth2.getBearerToken();
    }

    public MediaCategory getMediaCategoryFromMimeType(String mimeType) {

        if (mimeType.equals("image/gif")) {
            return MediaCategory.TWEET_GIF;
        }
        else if (mimeType.startsWith("image")) {
            return MediaCategory.TWEET_IMAGE;
        }
        else if (mimeType.startsWith("video")) {
            return MediaCategory.TWEET_VIDEO;
        }
        else return MediaCategory.TWEET_IMAGE;
    }

    public User getUserStats(String userName) throws IOException, InterruptedException {

        // https://api.twitter.com/2/users/by/username/:username
        final String url = "https://api.twitter.com/2/users/by/username/";
        final String userPublicMetrics = "user.fields=public_metrics";
        final String requestURL = url + userName + "?" + userPublicMetrics;

        client.setHeader("Authorization", oAuth2.getBearerAuthString());
        HttpResponse<String> httpResult = client.get(requestURL);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve user stats: " + httpResult.toString());
        }

        JSONObject user = new JSONObject(httpResult.body());
        return new User(
                new BigInteger(user.getJSONObject("data").getString("id")),
                user.getJSONObject("data").getString("username"),
                LocalDateTime.now(),
                user.getJSONObject("data").getJSONObject("public_metrics").getInt("followers_count"),
                user.getJSONObject("data").getJSONObject("public_metrics").getInt("following_count"),
                user.getJSONObject("data").getJSONObject("public_metrics").getInt("tweet_count"),
                user.getJSONObject("data").getJSONObject("public_metrics").getInt("listed_count")
                );
    }

    /**
     * Returns a tweet object from Twitter by ID.<br/>
     * <a href="https://api.twitter.com/2/tweets/:id">https://api.twitter.com/2/tweets/:id</a>
     * @param id the id of the tweet to be fetched.
     * @return a {@link Tweet} object containing the tweet
     * @throws IOException if an error occurs during communication with Twitter
     * @throws InterruptedException if the communication with Twitter is interrupted
     */
    public Tweet getTweet(String id) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        JSONObject tw;

        // https://api.twitter.com/2/tweets/:id
        // https://api.twitter.com/2/tweets?ids=N,N,N
        final String baseUrl = "https://api.twitter.com/2/tweets/" + id;

        final String publicTweetParams = "tweet.fields=author_id,created_at,id,text,public_metrics,referenced_tweets";
        final String authorizedTweetParams = "tweet.fields=non_public_metrics,organic_metrics";
        final String promotedTweetParam = "tweet.fields=promoted_metrics";

        // Retrieve tweet
        String url = baseUrl + "?" + publicTweetParams;
        client.setHeader("Authorization", oAuth2.getBearerAuthString());
        httpResult = client.get(url);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve tweet details: " + httpResult.toString() + ": " + httpResult.body());
        }

        tw = new JSONObject(httpResult.body()).getJSONObject("data");

        Tweet tweet = new Tweet();
        tweet.setId(tw.getString("id"));
        tweet.setText(tw.getString("text"));
        tweet.setCreatedAt(
                OffsetDateTime.ofInstant(
                        Instant.parse(
                            tw.getString("created_at")
                        ), ZoneOffset.UTC
                )
        );
        tweet.setAuthorId(tw.getString("author_id"));
        tweet.isRetweet(getRetweet(tw));

        // Public metrics

        JSONObject publicMetrics = tw.getJSONObject("public_metrics");
        tweet.getPublicMetrics().setLikeCount(publicMetrics.getInt("like_count"));
        tweet.getPublicMetrics().setReplyCount(publicMetrics.getInt("reply_count"));
        tweet.getPublicMetrics().setQuoteCount(publicMetrics.getInt("quote_count"));
        tweet.getPublicMetrics().setRetweetCount(publicMetrics.getInt("retweet_count"));

        // Get other metrics if OAuth1 is available (OAuth2 not supported by the API)
        if (null != oAuth1) {

            // Only get metrics when the tweet is less than 30 days old and not a retweet.
            // Metrics will no longer be available for tweets older than 30 days.
            // Metric are not available for Retweets
            if (tweet.getCreatedAt().isAfter(OffsetDateTime.now(ZoneId.of("UTC")).minusDays(30)) && !tweet.isRetweet()) {

                // Retrieve organic metrics
                url = baseUrl + "?" + authorizedTweetParams;
                client.setHeader("Authorization", oAuth1.getOAuthHeader("GET", url));
                httpResult = client.get(url);

                if (httpResult.statusCode() >= 400) {
                    throw new RuntimeException("Cannot retrieve tweet organic metrics: " + httpResult.toString());
                }

                tw = new JSONObject(httpResult.body()).getJSONObject("data");
                JSONObject organicMetrics = tw.getJSONObject("organic_metrics");
                Tweet.OrganicMetrics tweetOrganicMetrics = tweet.addOrganicMetrics();
                tweetOrganicMetrics.setImpressionCount(organicMetrics.getInt("impression_count"));
                tweetOrganicMetrics.setLikeCount(organicMetrics.getInt("like_count"));
                tweetOrganicMetrics.setReplyCount(organicMetrics.getInt("reply_count"));
                tweetOrganicMetrics.setRetweetCount(organicMetrics.getInt("retweet_count"));
                if (tw.has("url_link_clicks")) {
                    tweetOrganicMetrics.setUrlLinkClicks(organicMetrics.getInt("url_link_clicks"));
                }
                tweetOrganicMetrics.setUserProfileClicks(organicMetrics.getInt("user_profile_clicks"));

                JSONObject nonPublicMetrics = tw.getJSONObject("non_public_metrics");
                Tweet.NonPublicMetrics tweetNonPublicMetrics = tweet.addNonPublicMetrics();
                tweetNonPublicMetrics.setImpressionCount(nonPublicMetrics.getInt("impression_count"));
                if (tw.has("url_link_clicks")) {
                    tweetNonPublicMetrics.setUrlLinkClicks(nonPublicMetrics.getInt("url_link_clicks"));
                }
                tweetNonPublicMetrics.setUserProfileClicks(nonPublicMetrics.getInt("user_profile_clicks"));

                // Retrieve promoted metrics
                url = baseUrl + "?" + promotedTweetParam;
                client.setHeader("Authorization", oAuth1.getOAuthHeader("GET", url));
                httpResult = client.get(url);

                if (httpResult.statusCode() >= 400) {
                    throw new RuntimeException("Cannot retrieve tweet promoted metrics: " + httpResult.toString());
                }

                tw = new JSONObject(httpResult.body());
                // If tweet was not promoted, this will return false.
                if (tw.has("data")) {
                    tw = tw.getJSONObject("data").getJSONObject("promoted_metrics");
                    Tweet.PromotedMetrics promotedMetrics = tweet.addPromotedMetrics();
                    promotedMetrics.setImpressionCount(tw.getInt("impression_count"));
                    promotedMetrics.setLikeCount(tw.getInt("like_count"));
                    promotedMetrics.setReplyCount(tw.getInt("reply_count"));
                    promotedMetrics.setRetweetCount(tw.getInt("retweet_count"));
                    if (tw.has("url_link_clicks")) {
                        promotedMetrics.setUrlLinkClicks(tw.getInt("url_link_clicks"));
                    }
                    promotedMetrics.setUserProfileClicks(tw.getInt("user_profile_clicks"));
                }
            }
        }

        return tweet;
    }

    /**
     * Returns whether the tweet is a retweet or not.
     * @param tw the tweet to check as a {@link JSONObject}.
     * @return true if the tweet is a retweet, otherwise false.
     */
    private boolean getRetweet(JSONObject tw) {
        if (tw.has("referenced_tweets")) {
            JSONArray references = tw.getJSONArray("referenced_tweets");
            for (int i=0; i<references.length(); i++) {
                if ("retweeted".equals(references.getJSONObject(i).getString("type"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Gets a list of the latest Tweet Ids for a given Twitter username/handle.
     * @param userName the Twitter username/handle.
     * @param maxTweets the maximum number of tweets to return.
     * @return a String array with Tweet Ids.
     * @throws IOException if an error occurs during communication with Twitter.
     * @throws InterruptedException if the communication with Twitter is interrupted.
     */
    public ArrayList<String> getTweetIds(String userName, Integer maxTweets) throws IOException, InterruptedException {
        ArrayList<String> tweetList = new ArrayList<>();
        return getTweetIds(userName,  tweetList, maxTweets, null);
    }

    /**
     * Gets a list of all Tweet Ids for a given Twitter username/handle.
     * Note, depending on how many Tweets a user has made, this function may
     * return a large list of Tweets back.
     * Also, there are rate limits imposed by Twitter that may prevent
     * fetching all Tweets ever posted.
     * @param userName the Twitter username/handle.
     * @return a String array with Tweet Ids.
     * @throws IOException if an error occurs during communication with Twitter.
     * @throws InterruptedException if the communication with Twitter is interrupted.
     */
    public ArrayList<String> getTweetIds(String userName) throws IOException, InterruptedException {
        ArrayList<String> tweetList = new ArrayList<>();
        return getTweetIds(userName, tweetList, null, null);
    }

    /**
     * Recursive function to fetch all Tweet Ids.
     * @param userName the Twitter username/handle.
     * @param tweetList the String Array to append to.
     * @param maxTweets the maximum number to tweets to fetch.
     *                  If null, the function tries to fetch all Tweets.
     * @param pagination_token the pagination_token from Twitter to get the next Tweets.
     * @return a String array with Tweet Ids.
     * @throws IOException if an error occurs during communication with Twitter.
     * @throws InterruptedException if the communication with Twitter is interrupted.
     */
    private ArrayList<String> getTweetIds(String userName, ArrayList<String> tweetList, Integer maxTweets, String pagination_token) throws IOException, InterruptedException {

        User user = getUserStats(userName);
        String url = "https://api.twitter.com/2/users/" + user.userId() + "/tweets?max_results=100";
        if (null != pagination_token && !pagination_token.isEmpty()) {
            url += "&pagination_token=" + pagination_token;
        }
        client.setHeader("Authorization", oAuth2.getBearerAuthString());
        HttpResponse<String> httpResult = client.get(url);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve tweet details: " + httpResult.toString());
        }

        JSONObject payload = new JSONObject(httpResult.body());

        JSONArray tweets = payload.getJSONArray("data");
        for (int i = 0; i < tweets.length(); i++) {
            tweetList.add(tweets.getJSONObject(i).getString("id"));
        }

        if (null != maxTweets && tweetList.size() >= maxTweets) {
            // Trim list to max size of tweets (last call may have gone over that limit)
            tweetList.subList(maxTweets, tweetList.size()).clear();
            return tweetList;
        }

        if (payload.getJSONObject("meta").has("next_token")) {
            getTweetIds(userName, tweetList, maxTweets, payload.getJSONObject("meta").getString("next_token"));
        }

        return tweetList;
    }

    /**
     * Posts a new tweet on Twitter.
     * @param text the text of the tweet.
     * @return a new Twitter object directly fetched after its creation.
     */
    public Tweet postTweet(String text) throws IOException, InterruptedException {
        return postTweet(text, null);
    }

    public Tweet postTweetWithMedia(String text, List<Media> media) throws IOException, InterruptedException {
        ArrayList<Media> tweetMedias = new ArrayList<>(4);

        // Upload media to Twitter and store Twitter ID.
        for (Media m : media) {
            m.setId(uploadMedia(m));
        }

        // Post tweet with uploaded media.
        return postTweet(text, media);
    }

    /**
     * Posts a new tweet on Twitter.
     * @param text the text of the tweet.
     * @param media optional, already uploaded media to attach to the tweet.
     * @return a new Twitter object directly fetched after its creation.
     */
    public Tweet postTweet(String text, List<Media> media) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        JSONObject tweet = new JSONObject();
        JSONObject response;

        // https://api.twitter.com/2/tweets
        final String baseUrl = "https://api.twitter.com/2/tweets";

        tweet.put("text", text);

        // Attach media if it has been passed on
        if (null != media) {
            JSONObject mediaIds = new JSONObject();
            for (Media m : media) {
                mediaIds.append("media_ids", m.getId());
            }
            tweet.put("media", mediaIds);
        }

        client.setHeader("Authorization", oAuth1.getOAuthHeader("POST", baseUrl));
        client.setHeader("Content-Type", "application/json");
        httpResult = client.post(baseUrl, tweet.toString());

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot post tweet: " + httpResult.toString());
        }

        response = new JSONObject(httpResult.body()).getJSONObject("data");
        return getTweet(response.getString("id"));
    }

    /**
     * Uploads a new Media to Twitter and returns a Twitter {@link Media} object.
     * @param media the {@link Media} object to upload to Twitter.
     * @return the Twitter Media ID.
     * @throws IOException any IO error that occurred during the upload.
     * @throws InterruptedException any interruption that occurred during the upload.
     */
    public String uploadMedia(Media media) throws IOException, InterruptedException {
        return uploadMedia(media.getContent(), media.getMimeType(), media.getMediaCategory()).getId();
    }

    /**
     * Uploads a new Media to Twitter and returns a Twitter {@link Media} object.
     * @param media the bytes of the media to upload.
     * @param mimeType the mime type of the media.
     * @param mediaCategory the Twitter media category.
     * @return a new Twitter {@link Media} object.
     * @throws IOException any IO error that occurred during the upload.
     * @throws InterruptedException any interruption that occurred during the upload.
     */
    public Media uploadMedia(byte[] media, String mimeType, MediaCategory mediaCategory) throws IOException, InterruptedException {

        final String baseURL = "https://upload.twitter.com/1.1/media/upload.json";

        Media twitterMedia = uploadMediaInit(baseURL, media.length, mimeType, mediaCategory);
        uploadMediaAppend(baseURL, twitterMedia.getId(), media);
        uploadMediaFinalize(baseURL, twitterMedia.getId());

        return twitterMedia;
    }

    private Media uploadMediaInit(String url, int totalLength, String mediaType, MediaCategory mediaCategory) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        JSONObject response;

        String body = "command=INIT&total_bytes=%d&media_category=%s&media_type=%s";

        httpResult = client.post(
                url,
                oAuth1.getOAuthHeader("POST", url, body.formatted(totalLength, mediaCategory.getKey(), mediaType), true),
                "application/x-www-form-urlencoded",
                body.formatted(totalLength, mediaCategory.getKey(), URLEncoder.encode(mediaType, StandardCharsets.UTF_8))
        );

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot initiate media upload: " + httpResult.toString());
        }

        response = new JSONObject(httpResult.body());
        if (response.has("media_id_string")) {
            return new Media(response.getString("media_id_string"), mediaType, mediaCategory);
        }
        else {
            throw new RuntimeException("Cannot retrieve media id: " + response.toString());
        }
    }

    private void uploadMediaAppend(String url, String mediaId, byte[] media) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;

        RESTClient.MultiPart parts = client.new MultiPart();

        parts.put("command", "APPEND");
        parts.put("media_id", mediaId);

        int oneMB = 1073741824;
        String mediaBase64 = Base64.getEncoder().encodeToString(media);

        int segmentIndex = 0;
        for (String segment : StringSplitter.split(mediaBase64, oneMB)) {

            parts.put("segment_index", String.valueOf(segmentIndex));
            parts.put("media_data", segment);

            httpResult = client.postMultiPart(url, parts, "base64", oAuth1.getOAuthHeader("POST", url, true));

            if (httpResult.statusCode() >= 400) {
                throw new RuntimeException("Cannot append media upload: " + httpResult.toString());
            }
            segmentIndex++;
        }
    }

    private void uploadMediaFinalize(String url, String mediaId) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        String body = "command=FINALIZE&media_id=%s";

        httpResult = client.post(
                url,
                oAuth1.getOAuthHeader("POST", url, body.formatted(mediaId), true),
                "application/x-www-form-urlencoded",
                body.formatted(mediaId));

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot finalize media upload: " + httpResult.toString());
        }
    }
}
