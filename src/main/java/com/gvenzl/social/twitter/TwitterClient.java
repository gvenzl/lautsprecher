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

import com.gvenzl.rest.RESTClient;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigInteger;
import java.net.http.HttpResponse;
import java.util.Date;

public class TwitterClient {

    private String bearerToken;

    private final RESTClient client;

    private final String baseURI = "https://api.twitter.com";
    private final String userLookup = "2/users/by/username";
    private final String userPublicMetrics = "user.fields=public_metrics";
    private final String tweetStats = "2/tweets";
    private final String tweetMetrics = "tweet.fields=non_public_metrics,public_metrics,organic_metrics,promoted_metrics";

    public TwitterClient(String bearerToken) {
        this.bearerToken = bearerToken;

        client = new RESTClient();
        client.setBearerToken(bearerToken);
    }

    public TwitterClient(String apiKey, String apiSecretKey) throws Exception {

        client = new RESTClient();
        client.setBasicAuthorization(apiKey, apiSecretKey);

        HttpResponse<String> httpResult = client.post(baseURI + "oauth2/token", "grant_type=client_credentials");

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Twitter Bearer Token cannot be retrieved: " + httpResult.toString());
        }

        JSONObject result = new JSONObject(httpResult.body());
        bearerToken = result.getString("access_token");
    }

    public TwitterUserStats getUserStats(String userName) throws IOException, InterruptedException {

        HttpResponse<String> httpResult = client.get(baseURI + "/" + userLookup + "/"  + userName + "?" + userPublicMetrics);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve user stats: " + httpResult.toString());
        }

        JSONObject userObject = new JSONObject(httpResult.body());
        return new TwitterUserStats(
                userObject.getJSONObject("data").getString("username"),
                new Date(),
                userObject.getJSONObject("data").getJSONObject("public_metrics").getInt("followers_count"),
                userObject.getJSONObject("data").getJSONObject("public_metrics").getInt("following_count"),
                userObject.getJSONObject("data").getJSONObject("public_metrics").getInt("tweet_count"),
                userObject.getJSONObject("data").getJSONObject("public_metrics").getInt("listed_count")
                );
    }

    public String getBearerToken() {
        return bearerToken;
    }

    public TweetStats getTweetStats(BigInteger tweetId) throws IOException, InterruptedException {
        HttpResponse<String> httpResult = client.get(baseURI + "/" + tweetStats + "/"  + tweetId.toString() + "?" + tweetMetrics);

        if (httpResult.statusCode() >= 400) {
            throw new RuntimeException("Cannot retrieve tweet stats: " + httpResult.toString());
        }

        JSONObject tweetObject = new JSONObject(httpResult.body());

        return new TweetStats();
    }
}
