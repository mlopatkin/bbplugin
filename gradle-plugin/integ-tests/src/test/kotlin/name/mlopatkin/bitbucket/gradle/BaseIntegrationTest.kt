/*
 * Copyright 2021 Mikhail Lopatkin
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
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.io.File

open class BaseIntegrationTest(private val gradleVersion: String) {
    @get:Rule
    val testProjectDir = TemporaryFolder()

    private val testHost = "localhost"
    private val testPort = 8888
    val apiUrl = "http://$testHost:$testPort/"

    private val pluginClasspath = System.getProperty("name.mlopatkin.bitbucket.plugin.classpath")
            .split(File.pathSeparatorChar)
            .map { File(it) }

    @get:Rule
    val wireMockRule = WireMockRule(
            WireMockConfiguration.options().bindAddress(testHost).port(testPort))


    fun gradleRunner(): GradleRunner {
        return GradleRunner.create()
                .withProjectDir(testProjectDir.root)
                .withGradleVersion(gradleVersion)
                .withPluginClasspath(pluginClasspath)
    }

    fun runBuild(vararg tasks: String): BuildResult {
        return gradleRunner().withTasks(*tasks).build()
    }

    fun buildGradle(text: String) {
        textFile(text.trimIndent(), "build.gradle")
    }

    fun buildGradleKts(text: String) {
        textFile(text.trimIndent(), "build.gradle.kts")
    }

    fun textFile(text: String, path: String) {
        testProjectDir.newFile(path).writeText(text)
    }

    inline fun assertPostRequested(url: String, block: RequestPatternBuilder.() -> Unit) {
        wireMockRule.verify(WireMock.postRequestedFor(WireMock.urlEqualTo(url)).also(block))
    }
}
