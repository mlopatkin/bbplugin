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

import okhttp3.Credentials;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * Adds HTTP Basic auth header to all requests that has no authorization header of their own.
 */
class AuthCredentialsSupplier implements Interceptor {
    private static final String AUTH_HEADER = "Authorization";

    private final String mCredentials;

    public AuthCredentialsSupplier(String clientId, String clientSecret) {
        mCredentials = Credentials.basic(clientId, clientSecret);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        if (request.header(AUTH_HEADER) == null) {
            request = request.newBuilder().addHeader(AUTH_HEADER, mCredentials).build();
        }
        return chain.proceed(request);
    }
}
