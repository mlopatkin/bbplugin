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

package name.mlopatkin.bitbucket.gradle;

import org.gradle.api.Project;
import org.gradle.api.provider.PropertyState;
import org.gradle.api.provider.Provider;

import name.mlopatkin.bitbucket.api.Bitbucket;

import javax.inject.Inject;

/**
 * Global bitbucket plugin configuration.
 */
public class BitbucketPluginExtension {
    public static final String PLUGIN_EXT_NAME = "bitbucket";

    private final PropertyState<String> mRepository;
    private final PropertyState<String> mUsername;
    private final PropertyState<String> mApplicationPassword;
    private final PropertyState<String> mBitbucketApiUrl;

    /** Constructor for Gradle to use. Do not call directly. */
    @Inject
    public BitbucketPluginExtension(Project project) {
        mRepository = project.property(String.class);
        mUsername = project.property(String.class);
        mApplicationPassword = project.property(String.class);
        mBitbucketApiUrl = project.property(String.class);
        mBitbucketApiUrl.set(Bitbucket.API_ENDPOINT);
    }

    /**
     * Sets a repository name to use.
     *
     * @param repository the repository name
     */
    public void setRepository(String repository) {
        mRepository.set(repository);
    }

    /**
     * Sets the username to use for authentication.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        mUsername.set(username);
    }

    /**
     * Sets the application password.
     *
     * @param applicationPassword the application password
     */
    public void setApplicationPassword(String applicationPassword) {
        mApplicationPassword.set(applicationPassword);
    }

    /**
     * Sets the Bitbucket API URL to use. It is mostly intended for functional testing of the plugin
     * itself. The default already points to the proper location.
     *
     * @param apiUrl the API url.
     */
    public void setBitbucketApiUrl(String apiUrl) {
        mBitbucketApiUrl.set(apiUrl);
    }

    Provider<String> getRepositoryProvider() {
        return mRepository;
    }

    Provider<String> getUsernameProvider() {
        return mUsername;
    }

    Provider<String> getApplicationPasswordProvider() {
        return mApplicationPassword;
    }

    Provider<String> getBitbucketApiUrlProvider() {
        return mBitbucketApiUrl;
    }
}
