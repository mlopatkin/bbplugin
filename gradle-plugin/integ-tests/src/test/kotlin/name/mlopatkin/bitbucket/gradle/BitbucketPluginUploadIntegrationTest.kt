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
package name.mlopatkin.bitbucket.gradle

import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.github.tomakehurst.wiremock.junit.WireMockRule
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption

private const val TEST_APP_PASSWORD = "1234567"
private const val TEST_USERNAME = "mlopatkin"

class BitbucketPluginUploadIntegrationTest {
    @get:Rule
    val testProjectDir = TemporaryFolder()

    @get:Rule
    var wireMockRule = WireMockRule(
            WireMockConfiguration.options().bindAddress("localhost").port(8888))

    private lateinit var mBuildFile: File

    @Before
    fun setup() {
        mBuildFile = testProjectDir.newFile("build.gradle")
        wireMockRule.stubFor(
                WireMock.post(
                        WireMock.urlEqualTo("/repositories/mlopatkin/snippets/downloads"))
                        .withBasicAuth(TEST_USERNAME, TEST_APP_PASSWORD)
                        .willReturn(WireMock.aResponse().withStatus(200)))
    }

    @Test
    fun testUploadingAFile() {
        val buildFileContent = """
            plugins {
                id "name.mlopatkin.bitbucket"
            }
            bitbucket {
                repository = 'snippets'
                username = '$TEST_USERNAME'
                applicationPassword = '$TEST_APP_PASSWORD'
                bitbucketApiUrl = 'http://localhost:8888/'
            }
            tasks.register("bitbucketUpload", name.mlopatkin.bitbucket.gradle.UploadTask) {
                fileToUpload = project.file('test_file.txt')
            }
            """.trimIndent()
        writeFile(mBuildFile, buildFileContent)
        writeFile(testProjectDir.newFile("test_file.txt"), "Test")
        val result = GradleRunner.create()
                .withProjectDir(testProjectDir.root)
                .withGradleVersion("6.0.1")
                .withArguments("bitbucketUpload", "--stacktrace")
                .withPluginClasspath(System.getProperty("name.mlopatkin.bitbucket.plugin.classpath").split(File.pathSeparatorChar).map { File(it) })
                .build()
        assertEquals(result.task(":bitbucketUpload")?.outcome
                ?: fail("Task didn't run"), TaskOutcome.SUCCESS)
        wireMockRule.verify(WireMock.postRequestedFor(WireMock.urlEqualTo("/repositories/mlopatkin/snippets/downloads")))
    }

    private fun writeFile(destination: File, content: String) {
        Files.write(destination.toPath(), setOf(content), StandardOpenOption.CREATE)
    }

}
