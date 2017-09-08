# Bitbucket API helper

This is a library to interact with [Bitbucket Cloud REST API][1]. The project also includes
command-line client and gradle plugin. It is written in Java 8.

## Gradle Plugin
This section will be written eventually. I'm working on the plugin right now.

## Hacking
### Code structure
 * api - the bindings to the API itself (core library)
 * cli - the command-line client
 * gradle-plugin - the gradle plugin

### Building
This project requires JDK 8 to build and run. Just run `./gradlew build` from the top dir and its
done. Gradle wrapper will do the rest of the work to download Gradle, project's dependencies,
build and test stuff.

[1]: https://developer.atlassian.com/cloud/bitbucket/about-bitbucket-cloud-rest-api/
