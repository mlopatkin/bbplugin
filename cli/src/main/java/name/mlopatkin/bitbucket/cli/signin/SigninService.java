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

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Authentication methods of Bitbucket REST API.
 * <p>
 * Reference is here:
 * <a href="https://developer.atlassian.com/bitbucket/api/2/reference/meta/authentication#oauth-2"
 * >Doc</a>.
 */
interface SigninService {

    String GRANT_TYPE_AUTH_CODE = "authorization_code";

    String GRANT_TYPE_REFRESH_TOKEN = "refresh_token";

    /**
     * The method exchanges a code from 3-legged oauth flow to an auth token and a refresh auth
     * token.
     *
     * @param grantType always {@link #GRANT_TYPE_AUTH_CODE}
     * @param code the code from Bitbucket
     * @return retrofit's Call to get a response
     */
    @FormUrlEncoded
    @POST("access_token")
    Call<SigninResponse> getAuthToken(@Field("grant_type") String grantType,
                                      @Field("code") String code);

    /**
     * This method exchanges refresh token to an auth token. Refresh token can be obtained via
     * {@link #getAuthToken(String, String)} call.
     *
     * @param grantType always {@link #GRANT_TYPE_REFRESH_TOKEN}
     * @param refreshToken the refresh token
     * @return retrofit's Call to get a response
     */
    @FormUrlEncoded
    @POST("access_token")
    Call<SigninResponse> refreshAuthToken(@Field("grant_type") String grantType,
                                          @Field("refresh_token") String refreshToken);
}
