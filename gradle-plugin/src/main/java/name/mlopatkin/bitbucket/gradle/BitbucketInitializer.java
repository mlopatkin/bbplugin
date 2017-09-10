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

import org.gradle.api.provider.Provider;

import name.mlopatkin.bitbucket.api.Bitbucket;
import name.mlopatkin.bitbucket.api.RequestAuthenticator;

import java.util.concurrent.Callable;

/**
 * Lazy initializer for {@link Bitbucket} object.
 */
class BitbucketInitializer implements Callable<Bitbucket>, AutoCloseable {
    private final Provider<String> mApiUrlProvider;
    private final Provider<String> mUsernameProvider;
    private final Provider<String> mApplicationPasswordProvider;

    private Bitbucket mBitbucket;

    public BitbucketInitializer(Provider<String> apiUrlProvider, Provider<String> usernameProvider,
            Provider<String> applicationPasswordProvider) {
        mApiUrlProvider = apiUrlProvider;
        mUsernameProvider = usernameProvider;
        mApplicationPasswordProvider = applicationPasswordProvider;
    }

    @Override
    public void close() {
        if (mBitbucket != null) {
            mBitbucket.close();
            mBitbucket = null;
        }
    }

    @Override
    public Bitbucket call() throws Exception {
        if (mBitbucket == null) {
            mBitbucket = new Bitbucket(
                    RequestAuthenticator.createForApplicationPassword(mUsernameProvider.get(),
                            mApplicationPasswordProvider.get()),
                    mApiUrlProvider.get());
        }
        return mBitbucket;
    }
}
