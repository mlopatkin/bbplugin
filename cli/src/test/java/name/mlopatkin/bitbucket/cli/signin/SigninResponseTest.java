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

package name.mlopatkin.bitbucket.cli.signin;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.junit.Assert;
import org.junit.Test;

public class SigninResponseTest {
    private static final String SOME_ACCESS_TOKEN = "SomeBase64EncodedToken";
    private static final String SOME_REFRESH_TOKEN = "SomeRefreshToken";

    private final Gson mGson = new Gson();

    @Test
    public void testJsonDeserialisation() throws Exception {
        JsonObject obj = new JsonObject();
        obj.addProperty("access_token", SOME_ACCESS_TOKEN);
        obj.addProperty("scopes", "repository:write");
        obj.addProperty("expires_in", 3600);
        obj.addProperty("refresh_token", SOME_REFRESH_TOKEN);
        obj.addProperty("token_type", "bearer");

        SigninResponse parsed = mGson.fromJson(obj, SigninResponse.class);

        Assert.assertEquals(SOME_ACCESS_TOKEN, parsed.getAccessToken());
        Assert.assertEquals(SOME_REFRESH_TOKEN, parsed.getRefreshToken());
    }
}
