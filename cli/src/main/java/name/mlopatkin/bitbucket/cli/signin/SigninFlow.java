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

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

/**
 * Class to help with interactive signin.
 */
public class SigninFlow {
    private static final String BITBUCKET_AUTH_ENDPOINT = "https://bitbucket.org/site/oauth2/";

    private final SigninService mSigninService;

    public SigninFlow(String clientId, String clientSecret) {
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthCredentialsSupplier(clientId, clientSecret))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BITBUCKET_AUTH_ENDPOINT)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build();

        mSigninService = retrofit.create(SigninService.class);
    }

    public String getAccessTokenForCode(String code) throws IOException {
        return mSigninService.getAuthToken(SigninService.GRANT_TYPE_AUTH_CODE, code).execute()
                             .body().getAccessToken();
    }
}
