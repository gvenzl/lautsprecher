/*
 * Since: July 2022
 * Author: gvenzl
 * Name: Platform.java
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

package com.gvenzl.database.repository.records;

public record Platform(
        Integer platformId,
        String name,
        String userId,
        String userName,
        String apiKey,
        String apiKeySecret,
        String accessToken,
        String accessTokenSecret,
        String bearerToken) {
    public Platform {
        java.util.Objects.requireNonNull(platformId);
        java.util.Objects.requireNonNull(name);
        java.util.Objects.requireNonNull(userId);
    }
}
