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

import com.github.tomakehurst.wiremock.client.BasicCredentials
import com.github.tomakehurst.wiremock.client.WireMock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

private const val TEST_APP_PASSWORD = "1234567"
private const val TEST_USERNAME = "mlopatkin"
private const val TEST_REPO = "snippets"
private const val DOWNLOADS_URL = "/repositories/$TEST_USERNAME/$TEST_REPO/downloads"

@RunWith(Parameterized::class)
class BitbucketPluginUploadIntegrationTest(gradleVersion: String)
    : BaseIntegrationTest(gradleVersion) {
    companion object {
        @Parameterized.Parameters(name = "Gradle {0}")
        @JvmStatic
        fun supportedGradleVersions(): Iterable<String> {
            return listOf("6.0.1", "6.9.1", "7.2")
        }
    }

    @Before
    fun setup() {
        wireMockRule.stubFor(
                WireMock.post(
                        WireMock.urlEqualTo(DOWNLOADS_URL))
                        .withBasicAuth(TEST_USERNAME, TEST_APP_PASSWORD)
                        .willReturn(WireMock.aResponse().withStatus(200)))
    }

    @Test
    fun `uploading existing file with Groovy DSL`() {
        val testFile = "testFile.txt"

        buildGradle("""
            plugins {
                id "name.mlopatkin.bitbucket"
            }
            ${groovyBitbucketConfig()}
            tasks.register("bitbucketUpload", name.mlopatkin.bitbucket.gradle.UploadTask) {
                fileToUpload = project.file('$testFile')
            }
            """)
        textFile("Test", testFile)

        runBuild(":bitbucketUpload").assertTaskSucceeded(":bitbucketUpload")

        assertFileUploaded(testFile, "Test")
    }

    @Test
    fun `uploading existing file with Kotlin DSL`() {
        val testFile = "testFile.txt"

        buildGradleKts("""
            import name.mlopatkin.bitbucket.gradle.UploadTask

            plugins {
                id("name.mlopatkin.bitbucket")
            }
            ${kotlinBitbucketConfig()}
            tasks.register<UploadTask>("bitbucketUpload") {
                fileToUpload.set(project.file("$testFile"))
            }
            """)
        textFile("Test", testFile)

        runBuild(":bitbucketUpload").assertTaskSucceeded(":bitbucketUpload")

        assertFileUploaded(testFile, "Test")
    }

    @Test
    fun `uploading generated file with Groovy DSL`() {
        val testFile = "testFile.txt"
        buildGradle("""
            plugins {
                id "name.mlopatkin.bitbucket"
            }
            ${groovyBitbucketConfig()}

            abstract class MyTask extends DefaultTask {
                @OutputFile
                abstract RegularFileProperty getOutput()

                @TaskAction
                void doStuff() {
                    output.get().asFile.text = 'Test'
                }
            }
            def makeFile = tasks.register("makeFile", MyTask) {
                output = project.layout.buildDirectory.file("$testFile")
            }
            tasks.register("bitbucketUpload", name.mlopatkin.bitbucket.gradle.UploadTask) {
                fileToUpload = makeFile.flatMap { it.output }
            }
            """)

        runBuild(":bitbucketUpload").assertTaskSucceeded(":bitbucketUpload")

        assertFileUploaded(testFile, "Test")
    }

    @Test
    fun `uploading generated file with Kotlin DSL`() {
        val testFile = "testFile.txt"
        buildGradleKts("""
            import name.mlopatkin.bitbucket.gradle.UploadTask

            plugins {
                id("name.mlopatkin.bitbucket")
            }
            ${kotlinBitbucketConfig()}

            abstract class MyTask : DefaultTask() {
                @get:OutputFile
                abstract val output: RegularFileProperty
                @TaskAction
                fun doStuff() {
                    output.get().getAsFile().writeText("Test")
                }
            }

            val makeFile = tasks.register<MyTask>("makeFile") {
                output.set(project.layout.buildDirectory.file("$testFile"))
            }
            tasks.register<UploadTask>("bitbucketUpload") {
                fileToUpload.set(makeFile.flatMap { it.output })
            }
            """)

        runBuild(":bitbucketUpload").assertTaskSucceeded(":bitbucketUpload")

        assertFileUploaded(testFile, "Test")
    }

    private fun kotlinBitbucketConfig(): String {
        return """
            bitbucket {
                repository.set("$TEST_REPO")
                username.set("$TEST_USERNAME")
                applicationPassword.set("$TEST_APP_PASSWORD")
                bitbucketApiUrl.set("$apiUrl")
            }
        """.trimStart()
    }

    private fun groovyBitbucketConfig(): String {
        return """
            bitbucket {
                repository = '$TEST_REPO'
                username = '$TEST_USERNAME'
                applicationPassword = '$TEST_APP_PASSWORD'
                bitbucketApiUrl = '$apiUrl'
            }
        """.trimStart()
    }

    private fun assertFileUploaded(fileName: String, fileBody: String) {
        assertPostRequested(DOWNLOADS_URL) {
            withBasicAuth(BasicCredentials(TEST_USERNAME, TEST_APP_PASSWORD))
            withAllRequestBodyParts(
                    WireMock.aMultipart("files")
                            .withHeader("Content-Type",
                                    WireMock.equalTo("application/octet-stream"))
                            .withHeader("Content-Disposition",
                                    WireMock.containing("filename=\"$fileName\""))
                            .withBody(WireMock.binaryEqualTo(fileBody.encodeToByteArray())))
        }
    }
}
