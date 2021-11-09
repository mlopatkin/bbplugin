# Bitbucket API helper

This is a library to interact with [Bitbucket Cloud REST API][1]. The project also includes
command-line client and gradle plugin. It is written in Java 8.

## Gradle Plugin
So far the plugin can only upload stuff to the "Downloads" section of the repository. This can be
done as follows (Kotlin DSL):
```
plugins {
  id("name.mlopatkin.bitbucket") version "0.5"
}
...
// General configuration
bitbucket {
  repository.set("myRepository")  // the name of the repository to upload into
  username.set("username")  // the username of the owner of the repository
  applicationPassword.set("my_app_password")  // the application password of the owner
  // Alternatively, you can get a password from, e.g. the environment variable
  applicationPassword.set(providers.environmentVariable("MY_APP_PASSWORD"))
}
// You have to define a task for each file you want to upload
tasks.register("bitbucketUpload", name.mlopatkin.bitbucket.gradle.UploadTask::class) {
  fileToUpload.set("path/to/file/to/upload")
}
// It is also possible to set up uploading a task output with implicit dependency edge
tasks.register("bitbucketUploadJar", name.mlopatkin.bitbucket.gradle.UploadTask::class) {
  fileToUpload.set(tasks.named<Jar>("jar").flatMap { it.archiveFile })
}
```

## Hacking
### Code structure
 * api - the bindings to the API itself (core library)
 * cli - the command-line client
 * gradle-plugin - the gradle plugin
   * integ-test - integration tests for the plugin that use shadowed JAR as an input.

### Building
This project requires JDK 8 to build and run. Just run `./gradlew build` from the top dir and its
done. Gradle wrapper will do the rest of the work to download Gradle, project's dependencies,
build and test stuff.

[1]: https://developer.atlassian.com/cloud/bitbucket/about-bitbucket-cloud-rest-api/
