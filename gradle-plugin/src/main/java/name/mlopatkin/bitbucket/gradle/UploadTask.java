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
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Nested;
import org.gradle.api.tasks.TaskAction;
import org.gradle.workers.WorkQueue;
import org.gradle.workers.WorkerExecutor;

import javax.inject.Inject;

/**
 * A task class to upload a single file to the Bitbucket project's "Downloads" tab.
 */
public abstract class UploadTask extends DefaultTask {
    private final BitbucketPluginExtension mBitbucketParams;

    /**
     * Do not call this constructor directly, use
     * {@link org.gradle.api.tasks.TaskContainer#register(String, Class)} instead.
     */
    @Inject
    public UploadTask() {
        mBitbucketParams = getProject().getExtensions().getByType(BitbucketPluginExtension.class);
    }

    /**
     * The file to upload.
     */
    @Input
    public abstract RegularFileProperty getFileToUpload();

    @Nested
    protected BitbucketPluginExtension getBitbucketParams() {
        return mBitbucketParams;
    }

    @Inject
    protected abstract WorkerExecutor getWorkerExecutor();

    @TaskAction
    void action() {
        WorkQueue workQueue = getWorkerExecutor().classLoaderIsolation(spec -> {
            spec.getClasspath().from()
        });
        workQueue.submit(UploadJob.class, parameters -> {
            parameters.getBaseUrl().set(getBitbucketParams().getBitbucketApiUrl());
            parameters.getRepository().set(getBitbucketParams().getRepository());
            parameters.getUsername().set(getBitbucketParams().getUsername());
            parameters.getPassword().set(getBitbucketParams().getApplicationPassword());
            parameters.getFileToUpload().set(getFileToUpload());
        });
    }
}

