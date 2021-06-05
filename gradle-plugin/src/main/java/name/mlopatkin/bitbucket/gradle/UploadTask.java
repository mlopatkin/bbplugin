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

import org.gradle.api.DefaultTask;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.TaskAction;

import name.mlopatkin.bitbucket.api.Bitbucket;

import java.io.File;
import java.util.concurrent.ExecutionException;

class UploadTask extends DefaultTask {
    public static final String UPLOAD_TASK_NAME = "bitbucketUpload";

    private final Property<String> mUsername;
    private final Property<String> mRepository;

    private Provider<Bitbucket> mBitbucket;

    private File mFileToUpload;

    public UploadTask() {
        mRepository = getProject().getObjects().property(String.class);
        mUsername = getProject().getObjects().property(String.class);
    }

    void setBitbucket(Provider<Bitbucket> bitbucket) {
        mBitbucket = bitbucket;
    }

    @Input
    public String getRepository() {
        return mRepository.get();
    }

    public void setRepository(String repo) {
        mRepository.set(repo);
    }

    void setRepositoryProvider(Provider<String> repo) {
        mRepository.set(repo);
    }

    @Input
    public String getUsername() {
        return mUsername.get();
    }

    public void setUsername(String username) {
        mUsername.set(username);
    }

    void setUsernameProvider(Provider<String> usernameProvider) {
        mUsername.set(usernameProvider);
    }

    @InputFile
    public File getFileToUpload() {
        return mFileToUpload;
    }

    public void setFileToUpload(File fileToUpload) {
        mFileToUpload = fileToUpload;
    }

    @TaskAction
    public void action() throws ExecutionException, InterruptedException {
        mBitbucket.get().getRepository(mUsername.get(), mRepository.get()).addDownloadFromFile(
                mFileToUpload).get();
    }
}

