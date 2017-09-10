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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.gradle.testkit.runner.TaskOutcome.SUCCESS;
import static org.junit.Assert.assertEquals;

import com.github.tomakehurst.wiremock.junit.WireMockRule;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Collections;

public class BitbucketPluginUploadIntegrationTest {

    @Rule
    public final TemporaryFolder testProjectDir = new TemporaryFolder();
    @Rule
    public WireMockRule mWireMockRule = new WireMockRule(
            options().bindAddress("localhost").port(8888));

    private File mBuildFile;

    private static final String TEST_APP_PASSWORD = "1234567";
    private static final String TEST_USERNAME = "mlopatkin";
    @Before
    public void setup() throws IOException {
        mBuildFile = testProjectDir.newFile("build.gradle");
        mWireMockRule.stubFor(post(
                urlEqualTo("/repositories/mlopatkin/snippets/downloads")).withBasicAuth(
                TEST_USERNAME, TEST_APP_PASSWORD)
                .willReturn(aResponse().withStatus(200)));
    }

    @Test
    public void testUploadingAFile() throws IOException {
        String buildFileContent = "plugins { id \"name.mlopatkin.bitbucket\"}\n"
                + "bitbucket {\n"
                + "repository = 'snippets'\n"
                + "username = '" + TEST_USERNAME + "'\n"
                + "applicationPassword = '" + TEST_APP_PASSWORD + "'\n"
                + "bitbucketApiUrl = 'http://localhost:8888/'\n"
                + "}\n"
                + "bitbucketUpload {\n"
                + "fileToUpload = project.file('test_file.txt')\n"
                + "}\n";
        writeFile(mBuildFile, buildFileContent);
        writeFile(testProjectDir.newFile("test_file.txt"), "Test");

        BuildResult result = GradleRunner.create()
                .withProjectDir(testProjectDir.getRoot())
                .withArguments("bitbucketUpload", "--stacktrace")
                .withPluginClasspath()
                .build();
        assertEquals(result.task(":bitbucketUpload").getOutcome(), SUCCESS);
    }

    private void writeFile(File destination, String content) throws IOException {
        Files.write(destination.toPath(), Collections.singleton(content),
                StandardOpenOption.CREATE);
    }
}
