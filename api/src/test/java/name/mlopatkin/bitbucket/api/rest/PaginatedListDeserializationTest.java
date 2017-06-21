/*
 * Copyright 2017 Mikhail Lopatkin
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
 */

package name.mlopatkin.bitbucket.api.rest;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class PaginatedListDeserializationTest {
    private final Gson mGson = new Gson();

    private final TypeToken<PaginatedList<String>> mTypeToken =
            new TypeToken<PaginatedList<String>>() {
            };

    @Test
    public void testParsingFullResponse() throws Exception {
        PaginatedList<String> list = mGson.fromJson(
                "{" +
                        "\"size\": 5421," +
                        "\"page\": 2," +
                        "\"next\": \"https://api.bitbucket" +
                        ".org/2.0/repositories/pypy/pypy/commits?page=3\"," +
                        "\"previous\": \"https://api.bitbucket" +
                        ".org/2.0/repositories/pypy/pypy/commits?page=1\"," +
                        " \"values\": [" +
                        "    \"Hello World\"," +
                        "    \"Send Me A Sign\"" +
                        "]}",
                mTypeToken.getType());

        assertEquals(
                Arrays.asList("Hello World", "Send Me A Sign"),
                list.getValues());
        assertEquals("https://api.bitbucket.org/2.0/repositories/pypy/pypy/commits?page=3",
                     list.getNextUrl());
        assertEquals("https://api.bitbucket.org/2.0/repositories/pypy/pypy/commits?page=1",
                     list.getPreviousUrl());
    }

    @Test
    public void testParsingEmptyResponse() throws Exception {
        PaginatedList<String> list = mGson.fromJson("{\"values\": []}",
                                                    mTypeToken.getType());

        assertEquals(
                Collections.emptyList(),
                list.getValues());
        assertNull(list.getNextUrl());
        assertNull(list.getPreviousUrl());
    }
}
