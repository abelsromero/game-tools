# CLAUDE.md

## Tests

### Requirements

Use GraalVM Community Edition (CE) for Java 25. Do not use Oracle GraalVM.
The native tests need the `native-image` tool, which GraalVM CE includes.

* GraalVM CE is open source (GPL v2 with the Classpath Exception). We can distribute the executables with no
  fee restrictions, and the exception lets us keep our own license for our code.

`.sdkmanrc` contains the version. To select it, run `sdk env`.

### Run the full test suite

    ./gradlew nativeTest

This command runs the JVM tests first, then compiles and runs the same tests as native executables.
CI runs the JVM tests and the native tests in two different jobs.

Gradle does not run a task again if its inputs did not change. To run all tasks again, add `--rerun-tasks`.
