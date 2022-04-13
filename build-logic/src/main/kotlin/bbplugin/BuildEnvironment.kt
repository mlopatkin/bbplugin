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

package bbplugin

import org.gradle.api.GradleException

object BuildEnvironment {
    val tag: String? = System.getenv("BITBUCKET_TAG")
    private val tagRe = Regex("^v(?<version>\\d+(?:\\.\\d)*)(?:-(?<rc>rc\\d+))?\$")
    private val parsedTag = tag?.let { tagRe.matchEntire(it) }

    val isCi = System.getenv("CI") != null
    val hasTag = parsedTag != null
    val isSnapshotBuild =
            !System.getenv("BBPLUGIN_SNAPSHOT_BUILD").equals("false", ignoreCase = true)
    private val isRcBuild get() = rcFromTag != null

    private val versionFromTag get() = parsedTag?.groups?.get("version")?.value
    private val rcFromTag get() = parsedTag?.groups?.get("rc")?.value

    fun checkTag() {
        if (tag != null && parsedTag == null) {
            throw GradleException("Unexpected tag format: '$tag'")
        }
    }

    private fun checkBaseVersion(baseVersion: String) {
        if (versionFromTag != null && baseVersion != versionFromTag) {
            throw GradleException("Expected base version $baseVersion to match tag version " +
                    "$versionFromTag (tag=$tag)")
        }
    }

    fun formatVersion(baseVersion: String): String {
        checkBaseVersion(baseVersion)
        return when {
            isSnapshotBuild -> "$baseVersion-SNAPSHOT"
            isRcBuild -> "$baseVersion-$rcFromTag"
            else -> baseVersion
        }
    }
}
