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
    id("bbplugin.shadowed-plugin")
    id("bbplugin.unit-tests")
}

description = "A Gradle plugin to work with the Bitbucket Cloud API."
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
