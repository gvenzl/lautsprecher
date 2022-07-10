/*
 * Since: May 2022
 * Author: gvenzl
 * Name: Media.java
 * Description: Represents a Twitter Media object.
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

package com.gvenzl.social.twitter.media;

public class Media {

    private String id;
    private final String mimeType;
    private final MediaCategory mediaCategory;
    private byte[] content;

    public Media(String id, String mimeType) {
        this.id = id;
        this.mimeType = mimeType;
        mediaCategory = MediaCategory.TWEET_IMAGE;
    }

    public Media(String id, String mimeType, MediaCategory mediaCategory) {
        this.id = id;
        this.mimeType = mimeType;
        this.mediaCategory = mediaCategory;
    }

    public Media(byte[] content, String mimeType, MediaCategory mediaCategory) {
        this.content = content;
        this.mimeType = mimeType;
        this.mediaCategory = mediaCategory;

    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMimeType() { return mimeType; }
    public MediaCategory getMediaCategory() { return mediaCategory; }
    public byte[] getContent() { return content; }
    public void setContent(byte[] content) {
        this.content = content;
    }

}
