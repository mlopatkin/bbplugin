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

import okhttp3.MultipartBody;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Url;

import java.util.concurrent.CompletableFuture;

public interface RepositoryEndpoint {
    @GET("repositories/{username}")
    CompletableFuture<PaginatedList<Repository>> getRepos(@Path("username") String username);

    @GET
    CompletableFuture<PaginatedList<Repository>> getOtherPage(@Url String pageUrl);

    @Multipart
    @POST("repositories/{username}/{repo_slug}/downloads")
    CompletableFuture<Void> createDownload(@Path("username") String username,
                                           @Path("repo_slug") String repository,
                                           @Part MultipartBody.Part file);
}
