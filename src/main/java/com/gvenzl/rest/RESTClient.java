/*
 * Since: February 2022
 * Author: gvenzl
 * Name: RESTClient.java
 * Description: REST client for interaction with Social Media APIs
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

package com.gvenzl.rest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

public class RESTClient {

    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();

    private String basicAuthorization = "";

    public void setBasicAuthorization(String username, String password) {
        basicAuthorization =
                "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    public void resetBasicAuthentication() {
        basicAuthorization = "";
    }

    public HttpResponse<String> get(String uri) throws IOException, InterruptedException {
        HttpRequest.Builder httpBuilder = buildRequest(uri);
        httpBuilder.GET();
        return send(httpBuilder.build());
    }

    public HttpResponse<String> post(String uri, String body) throws IOException, InterruptedException {
        HttpRequest.Builder httpBuilder = buildRequest(uri);
        httpBuilder
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body));

        return send(httpBuilder.build());
    }

    private HttpRequest.Builder buildRequest(String uri) {
        HttpRequest.Builder httpBuilder = HttpRequest.newBuilder();
        httpBuilder.uri(URI.create(uri));

        if (!basicAuthorization.isEmpty()) {
            httpBuilder
                    .header("Authorization", basicAuthorization);
        }

        return httpBuilder;
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
