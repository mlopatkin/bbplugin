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

import org.gradle.BuildResult;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

/**
 * Plugin to interact with Bitbucket Cloud API from a Gradle build.
 */
@SuppressWarnings("unused")
class BitbucketPlugin implements Plugin<Project> {
    private BitbucketInitializer mBitbucketInitializer;

    @Override
    public void apply(Project project) {
        BitbucketPluginExtension extension = project.getExtensions().create(
                BitbucketPluginExtension.PLUGIN_EXT_NAME,
                BitbucketPluginExtension.class, project.getObjects());

        mBitbucketInitializer = new BitbucketInitializer(extension.getBitbucketApiUrlProvider(),
                extension.getUsernameProvider(), extension.getApplicationPasswordProvider());

        UploadTask uploadTask = project.getTasks().create(UploadTask.UPLOAD_TASK_NAME,
                UploadTask.class);

        uploadTask.setUsernameProvider(extension.getUsernameProvider());
        uploadTask.setRepositoryProvider(extension.getRepositoryProvider());

        uploadTask.setBitbucket(project.provider(mBitbucketInitializer));

        project.getGradle().buildFinished(this::cleanup);
    }

    private void cleanup(BuildResult buildResult) {
        mBitbucketInitializer.close();
    }
}
