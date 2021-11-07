import com.github.jengelman.gradle.plugins.shadow.tasks.ConfigureShadowRelocation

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
@Suppress("DSL_SCOPE_VIOLATION")  // https://youtrack.jetbrains.com/issue/KTIJ-19369
plugins {
    id("bbplugin.plugin")
    id("bbplugin.unit-tests")

    alias(libs.plugins.shadow)
}

val shadowImplementation: Configuration by configurations.creating

configurations {
    compileOnly {
        extendsFrom(shadowImplementation)
    }
    testImplementation {
        extendsFrom(shadowImplementation)
    }
}

dependencies {
    shadowImplementation(project(":api"))
}

gradlePlugin {
    plugins {
        create("bitbucketPlugin") {
            id = "name.mlopatkin.bitbucket"
            implementationClass = "name.mlopatkin.bitbucket.gradle.BitbucketPlugin"
        }
    }
}

// The shadowJar configuration is based on
// https://github.com/JLLeitschuh/ktlint-gradle/blob/master/plugin/build.gradle.kts
val relocateShadowJar = tasks.register<ConfigureShadowRelocation>("relocateShadowJar") {
    prefix = "${project.group}.shadow"
    target = tasks.shadowJar.get()
}

tasks.shadowJar.configure {
    dependsOn(relocateShadowJar)
    minimize()
    archiveClassifier.set("")
    configurations = listOf(shadowImplementation)
}

// Add shadow jar to the Gradle module metadata api and runtime configurations
artifacts {
    runtimeElements(tasks.shadowJar)
    apiElements(tasks.shadowJar)
}

tasks.whenTaskAdded {
    if (name == "publishPluginJar" || name == "generateMetadataFileForPluginMavenPublication") {
        dependsOn(tasks.shadowJar)
    }
}

// Disabling default jar task as it is overridden by shadowJar
tasks.jar.configure {
    enabled = false
}

// Need to move publishing configuration into afterEvaluate {}
// to override changes done by "com.gradle.plugin-publish" plugin in afterEvaluate {} block
// See PublishPlugin class for details
afterEvaluate {
    publishing {
        publications {
            withType<MavenPublication> {
                // Special workaround to publish shadow jar instead of normal one. Name to override peeked here:
                // https://github.com/gradle/gradle/blob/master/subprojects/plugin-development/src/main/java/org/gradle/plugin/devel/plugins/MavenPluginPublishPlugin.java#L73
                if (name == "pluginMaven") {
                    setArtifacts(listOf(tasks.shadowJar.get()))
                }
            }
        }
    }
}
