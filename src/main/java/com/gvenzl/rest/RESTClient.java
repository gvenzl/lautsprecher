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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class RESTClient {

    /**
     * The underlying HTTP client being used.
     */
    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();

    /**
     * The headers for the request.
     */
    private final HashMap<String, String> headers = new HashMap<>();

    /**
     * Sets basic authentication headers.
     * @param username The username for basic authentication.
     * @param password The password for basic authentication.
     */
    public void setBasicAuthorization(String username, String password) {
        headers.put("Authorization",
                "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes()));
        headers.put("Content-Type", "application/x-www-form-urlencoded");
    }

    /**
     * Sets an additional header for the request.
     * @param key the header key.
     * @param value the header value.
     */
    public void setHeader(String key, String value) {
        headers.put(key, value);
    }

    /**
     * Resets the headers between request.
     */
    public void resetHeaders() {
        headers.clear();
    }

    /**
     * Sends a GET request.
     * @param uri the URI to request.
     * @return the result of the GET request.
     * @throws IOException if an error occurs during the request.
     * @throws InterruptedException if the request was interrupted.
     */
    public HttpResponse<String> get(String uri) throws IOException, InterruptedException {
        HttpResponse<String> result = send(buildRequest(uri).GET().build());
        resetHeaders();
        return result;
    }

    /**
     * Sends a POST request.
     * @param uri the URI to request.
     * @param authorization the authorization string to use for the HTTP "Authorization" header.
     * @param contentType the content type to use for the HTTP "Content-Type" header.
     * @param body the body to post.
     * @return the result of the POST request
     * @throws IOException if any error occurs during the request.
     * @throws InterruptedException if the request was interrupted.
     */
    public HttpResponse<String> post (String uri, String authorization, String contentType, String body)
            throws IOException, InterruptedException {
        headers.put("Authorization", authorization);
        headers.put("Content-Type", contentType);
        return post(uri, body);
    }
    /**
     * Sends a POST request.
     * @param uri the URI to request.
     * @param body the body to post.
     * @return the result of the POST request.
     * @throws IOException if any error occurs during the request.
     * @throws InterruptedException if the request was interrupted.
     */
    public HttpResponse<String> post(String uri, String body) throws IOException, InterruptedException {
        HttpRequest.Builder httpBuilder = buildRequest(uri);
        httpBuilder.POST(HttpRequest.BodyPublishers.ofString(body));

        return send(httpBuilder.build());
    }

    private HttpRequest.Builder buildRequest(String uri) {
        HttpRequest.Builder httpBuilder = HttpRequest.newBuilder();
        httpBuilder.uri(URI.create(uri));

        for (Map.Entry<String, String > entry : headers.entrySet()) {
            httpBuilder.header(entry.getKey(), entry.getValue());
        }

        return httpBuilder;
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> postMultiPart(String uri, MultiPart parts, String contentTransferEncoding, String authorization)
            throws IOException, InterruptedException {

        String boundary =  "==" + parts.hashCode();

        if (null != contentTransferEncoding) {
            headers.put("Content-Transfer-Encoding", contentTransferEncoding);
        }

        StringBuilder bodyBuilder = new StringBuilder();

        for (Map.Entry<String, String> part : parts.getParts().entrySet()) {
            bodyBuilder.append("--").append(boundary).append("\r\n");
            bodyBuilder.append("Content-Disposition: form-data; name=\"").append(part.getKey()).append("\"\r\n");
            bodyBuilder.append("\r\n");
            bodyBuilder.append(part.getValue()).append("\r\n");
        }
        bodyBuilder.append("--").append(boundary).append("--").append("\r\n");

        return post(uri, authorization, "multipart/form-data; boundary=" + boundary, bodyBuilder.toString());
    }

    public class MultiPart {

        @Override
        public int hashCode() {
            return parts.hashCode();
        }

        private final LinkedHashMap<String, String> parts = new LinkedHashMap<>();

        public void put (String key, String value) {
            parts.put(key, value);
        }

        public LinkedHashMap<String, String> getParts() {
            return parts;
        }
    }

}

