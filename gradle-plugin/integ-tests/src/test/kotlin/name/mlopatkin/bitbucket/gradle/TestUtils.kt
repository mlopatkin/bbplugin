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

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert

/**
 * Verifies that the task was executed and completed successfully.
 *
 * @param taskPath the path of the task, e.g. `":bitbucketUpload"`
 */
fun BuildResult.assertTaskSucceeded(taskPath: String) {
    val outcome = task(taskPath)?.outcome ?: Assert.fail("Task $taskPath didn't run")
    Assert.assertEquals("Expected $taskPath to succeed", TaskOutcome.SUCCESS, outcome)
}

fun GradleRunner.withTasks(vararg tasks: String): GradleRunner {
    return withArguments("--stacktrace", *tasks)
}
