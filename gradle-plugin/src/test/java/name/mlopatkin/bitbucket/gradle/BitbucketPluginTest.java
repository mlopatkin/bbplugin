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

import static org.gradle.testkit.runner.TaskOutcome.SUCCESS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class BitbucketPluginTest {

    @Rule
    public final TemporaryFolder testProjectDir = new TemporaryFolder();
    private File mBuildFile;

    @Before
    public void setup() throws IOException {
        mBuildFile = testProjectDir.newFile("build.gradle");
    }

    @Test
    public void testUploadTaskAsHelloWorld() throws IOException {
        String buildFileContent = "plugins { id \"name.mlopatkin.bitbucket\"}\n"
                + "bitbucketUpload {\n"
                + "repository = 'snippets'"
                + "}\n";
        writeFile(mBuildFile, buildFileContent);

        BuildResult result = GradleRunner.create()
                .withProjectDir(testProjectDir.getRoot())
                .withArguments("bitbucketUpload")
                .withPluginClasspath()
                .build();
        assertTrue(result.getOutput().contains("snippets"));
        assertEquals(result.task(":bitbucketUpload").getOutcome(), SUCCESS);
    }

    private void writeFile(File destination, String content) throws IOException {
        BufferedWriter output = null;
        try {
            output = new BufferedWriter(new FileWriter(destination));
            output.write(content);
        } finally {
            if (output != null) {
                output.close();
            }
        }
    }

    @Test
    public void testBbPlugin() throws Exception {
        Project project = ProjectBuilder.builder().build();
        project.getPluginManager().apply("name.mlopatkin.bitbucket");
    }
}
