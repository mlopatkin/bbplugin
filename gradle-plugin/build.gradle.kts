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
plugins {
    id("bbplugin.plugin")
    id("bbplugin.unit-tests")
}

// Bundled dependencies
val bundled: Configuration by configurations.creating

dependencies {
    compileOnly(project(":api"))

    bundled(project(":api", configuration = "shadow"))

    testImplementation(libs.test.wiremock)
}

tasks.named<ProcessResources>("processResources") {
    into("name/mlopatkin/bitbucket/gradle") {
        from(bundled.asFileTree)
        rename { "api.jar" }
    }
}

gradlePlugin {
    plugins {
        create("bitbucketPlugin") {
            id = "name.mlopatkin.bitbucket"
            implementationClass = "name.mlopatkin.bitbucket.gradle.BitbucketPlugin"
        }
    }
}
