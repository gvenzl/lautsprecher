/*
 * Since: March 2022
 * Author: gvenzl
 * Name: ConfigKeys.java
 * Description: Contains ConfigKeys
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

package com.gvenzl.config;

public enum ConfigKeys {

    DATABASE_TYPE("databaseType"),
    DATABASE_HOST("databaseHost"),
    DATABASE_PORT("databasePort"),
    DATABASE_NAME("databaseName"),
    DATABASE_USER("databaseUser"),
    DATABASE_PASSWORD("databasePassword");

    private String key;

    ConfigKeys(String key) {
        this.key = key;
    }

    private String getKey() {
        return key;
    }

}
