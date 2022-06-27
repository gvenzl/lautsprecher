/*
 * Since: June 2022
 * Author: gvenzl
 * Name: StringSplitter.java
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

package com.gvenzl.utils;

public class StringSplitter {

    public static String[] split(String string, int length) {

        int bytesRead = 0;
        int offset;
        int segments = string.length() / length;

        // if the String cannot be divided in equal lengths, add one segment
        if (string.length() % length > 0 ) {
            segments += 1;
        }

        String[] result = new String[segments];

        for (int segment=0; segment<segments; segment++) {
            // Read next offset, either full length as provided or
            // for the last segment to whatever bytes remain
            offset = Math.min(length, string.length()-bytesRead);
            result[segment] = string.substring(bytesRead, bytesRead+offset);
            bytesRead += offset;
        }

        return result;
    }
}
