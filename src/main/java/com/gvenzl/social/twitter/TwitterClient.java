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

import com.gvenzl.oauth.LogLevel;
import com.gvenzl.oauth.SimpleOAuth1;
import com.gvenzl.oauth.SimpleOAuth2;
import com.gvenzl.rest.RESTClient;
import com.gvenzl.social.twitter.media.Media;
import com.gvenzl.social.twitter.media.MediaCategory;
import com.gvenzl.social.twitter.stats.user.UserStats;
import com.gvenzl.utils.StringSplitter;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Base64;

public class TwitterClient {

    private final RESTClient client;
    private final SimpleOAuth1 oAuth1;
    private final SimpleOAuth2 oAuth2;
    private final String consumerKey;
    private final String consumerKeySecret;
    private final String accessToken;
    private final String accessTokenSecret;
    private final String bearerToken;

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
        this.consumerKey = consumerKey;
        this.consumerKeySecret = consumerKeySecret;
        this.accessToken = accessToken;
        this.accessTokenSecret = accessTokenSecret;

        oAuth1 = new SimpleOAuth1(consumerKey, consumerKeySecret, accessToken, accessTokenSecret);
        oAuth1.setLogLevel(LogLevel.DEBUG);
        oAuth2 = new SimpleOAuth2(consumerKey, consumerKeySecret, "https://api.twitter.com/oauth2/token");
        bearerToken = oAuth2.getBearerToken();
    }

    /**
     * Return the OAuth2 bearer token.
     * @return the bearer token.
     */
    public String getBearerToken() {
        return bearerToken;
    }

    public UserStats getUserStats(String userName) throws IOException, InterruptedException {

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
        return new UserStats(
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

        Tweet tweet = new Tweet();

        final String tweetFields = "tweet.fields=author_id,created_at,id,text";
        final String publicMetrics = "tweet.fields=public_metrics";
        final String nonPublicMetrics = "tweet.fields=non_public_metrics";
        final String organicMetrics = "tweet.fields=organic_metrics";
        final String promotedMetrics = "tweet.fields=promoted_metrics";

        // Retrieve tweet
        String url = baseUrl + "?" + tweetFields;
        client.setHeader("Authorization", oAuth2.getBearerAuthString());
        httpResult = client.get(url);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve tweet details: " + httpResult.toString());
        }

        tw = new JSONObject(httpResult.body()).getJSONObject("data");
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

        // Retrieve public metrics
        url = baseUrl + "?" + publicMetrics;
        client.setHeader("Authorization", oAuth2.getBearerAuthString());
        httpResult = client.get(url);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve public tweet public metrics: " + httpResult.toString());
        }

        tw = new JSONObject(httpResult.body()).getJSONObject("data").getJSONObject("public_metrics");
        tweet.getPublicMetrics().setLikeCount(tw.getInt("like_count"));
        tweet.getPublicMetrics().setReplyCount(tw.getInt("reply_count"));
        tweet.getPublicMetrics().setQuoteCount(tw.getInt("quote_count"));
        tweet.getPublicMetrics().setRetweetCount(tw.getInt("retweet_count"));

        // Get other metrics if OAuth1 is available (OAuth2 not supported by the API)
        // and the tweet is less than 30 days old.
        // Metrics will no longer be available for tweets older than 30 days.
        if (null != oAuth1) {

            if (tweet.getCreatedAt().isAfter(OffsetDateTime.now(ZoneId.of("UTC")).minusDays(30))) {

                // Retrieve organic metrics
                url = baseUrl + "?" + organicMetrics;
                client.setHeader("Authorization", oAuth1.getOAuthHeader("GET", url));
                httpResult = client.get(url);

                if (httpResult.statusCode() >= 400) {
                    throw new RuntimeException("Cannot retrieve public tweet organic metrics: " + httpResult.toString());
                }

                tw = new JSONObject(httpResult.body()).getJSONObject("data").getJSONObject("organic_metrics");
                tweet.getOrganicMetrics().setImpressionCount(tw.getInt("impression_count"));
                tweet.getOrganicMetrics().setLikeCount(tw.getInt("like_count"));
                tweet.getOrganicMetrics().setReplyCount(tw.getInt("reply_count"));
                tweet.getOrganicMetrics().setRetweetCount(tw.getInt("retweet_count"));
                if (tw.has("url_link_clicks")) {
                    tweet.getOrganicMetrics().setUrlLinkClicks(tw.getInt("url_link_clicks"));
                }
                tweet.getOrganicMetrics().setUserProfileClicks(tw.getInt("user_profile_clicks"));

                // Retrieve non-public metrics
                url = baseUrl + "?" + nonPublicMetrics;
                client.setHeader("Authorization", oAuth1.getOAuthHeader("GET", url));
                httpResult = client.get(url);

                if (httpResult.statusCode() >= 400) {
                    throw new RuntimeException("Cannot retrieve public tweet non-public metrics: " + httpResult.toString());
                }

                tw = new JSONObject(httpResult.body()).getJSONObject("data").getJSONObject("non_public_metrics");
                tweet.getNonPublicMetrics().setImpressionCount(tw.getInt("impression_count"));
                if (tw.has("url_link_clicks")) {
                    tweet.getNonPublicMetrics().setUrlLinkClicks(tw.getInt("url_link_clicks"));
                }
                tweet.getNonPublicMetrics().setUserProfileClicks(tw.getInt("user_profile_clicks"));

                // Retrieve promoted metrics
                url = baseUrl + "?" + promotedMetrics;
                client.setHeader("Authorization", oAuth1.getOAuthHeader("GET", url));
                httpResult = client.get(url);

                if (httpResult.statusCode() >= 400) {
                    throw new RuntimeException("Cannot retrieve public tweet promoted metrics: " + httpResult.toString());
                }

                tw = new JSONObject(httpResult.body());
                if (tw.has("data")) {
                    tw = tw.getJSONObject("data").getJSONObject("promoted_metrics");
                    tweet.getPromotedMetrics().setImpressionCount(tw.getInt("impression_count"));
                    tweet.getPromotedMetrics().setLikeCount(tw.getInt("like_count"));
                    tweet.getPromotedMetrics().setReplyCount(tw.getInt("reply_count"));
                    tweet.getPromotedMetrics().setRetweetCount(tw.getInt("retweet_count"));
                    if (tw.has("url_link_clicks")) {
                        tweet.getPromotedMetrics().setUrlLinkClicks(tw.getInt("url_link_clicks"));
                    }
                    tweet.getPromotedMetrics().setUserProfileClicks(tw.getInt("user_profile_clicks"));
                }
            }
        }

        return tweet;
    }

    /**
     * Posts a new tweet on Twitter.
     * @param text the text of the tweet.
     * @return a new Twitter object directly fetched after its creation.
     */
    public Tweet postTweet(String text) throws IOException, InterruptedException {
        return postTweet(text, null);
    }

    /**
     * Posts a new tweet on Twitter.
     * @param text the text of the tweet.
     * @param media optional media to attach to the tweet.
     * @return a new Twitter object directly fetched after its creation.
     */
    public Tweet postTweet(String text, Media[] media) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        JSONObject tweet = new JSONObject();
        JSONObject response;

        // https://api.twitter.com/2/tweets
        final String baseUrl = "https://api.twitter.com/2/tweets";

        tweet.put("text", text);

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

    public Media uploadMedia(byte[] media, String mimeType, MediaCategory mediaCategory) throws IOException, InterruptedException {

        final String baseURL = "https://upload.twitter.com/1.1/media/upload.json";

        Media twitterMedia = uploadMediaInit(baseURL, media.length, mimeType, mediaCategory);
        uploadMediaAppend(baseURL, twitterMedia.getId(), media);
        uploadMediaFinalize(baseURL, twitterMedia.getId());

        return twitterMedia;
    }

    private Media uploadMediaInit(String baseURL, int totalLength, String mediaType, MediaCategory mediaCategory) throws IOException, InterruptedException {

        HttpResponse<String> httpResult;
        JSONObject response;

        String body = "command=INIT&total_bytes=%d&media_category=%s&media_type=%s";

        httpResult = client.post(
                baseURL,
                oAuth1.getOAuthHeader("POST", baseURL, body.formatted(totalLength, mediaCategory.getKey(), mediaType), true),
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

    private void uploadMediaAppend(String baseURL, String mediaId, byte[] media) throws IOException, InterruptedException {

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

            httpResult = client.postMultiPart(baseURL, parts, "base64", oAuth1.getOAuthHeader("POST", baseURL, true));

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
