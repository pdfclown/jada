Jada > [Documentation](README.md) >

# Building

This document describes how to set up your development environment to build and test the Jada project.

## Prerequisites

- [Prerequisites](https://github.com/pdfclown/pdfclown-common/blob/v0.10.0/docs/common/building.md#prerequisites) < pdfClown.org
- **JDK 17 location**

  In order to enable mandatory strict cross-compilation (see `system` javac option), the location of JDK 17 MUST be defined via `jdk17.home` property in Maven [`settings.xml`](https://maven.apache.org/settings.html) file, like this:

  ```xml
  <settings>
    <profiles>
      <profile>
        <id>jdk-homes</id>
        <properties>
          <jdk17.home>/path/to/jdk17</jdk17.home>
        </properties>
      </profile>
    </profiles>
    <activeProfiles>
      <activeProfile>jdk-homes</activeProfile>
    </activeProfiles>
  </settings>
  ```

## Setup

1. [Setup](https://github.com/pdfclown/pdfclown-common/blob/v0.10.0/docs/common/building.md#setup) < pdfClown.org

2. that's all! :tada: Now you are ready to build (see next section) — happy development!

## Building

See [Building](https://github.com/pdfclown/pdfclown-common/blob/v0.10.0/docs/common/building.md#building-1) < pdfClown.org

## Debugging

Debug configurations for Intellij IDEA and Eclipse IDE are available under "[conf](../conf)" directory. Jada can be debugged against any project, provided these steps are followed (here Apache Maven is assumed as build system):

1. **create the Javadoc configuration** ("options", "packages", "argfile" files), running the following CLI command in the folder of the target project:

   ```bash
   mvn javadoc:javadoc -Ddebug
   ```

    > [!TIP]
    > It's recommended, whenever possible, to use project-specific `./mvnw` (Maven Wrapper) command instead of global `mvn`.


2. **execute the debug launcher** ("Jada DEBUG") in your IDE, selecting it among the Debug Configurations. In the interactive console, enter the folder of the target project when prompted for `javadocTargetDir` argument.
