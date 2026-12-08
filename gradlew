#!/usr/bin/env sh
# Bootstrap helper for environments where the official wrapper JAR is not
# checked in yet. CI generates the official wrapper before invoking this file.
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -s "$WRAPPER_JAR" ]; then
  echo "Gradle Wrapper JAR is not present. Run: gradle wrapper --gradle-version 8.7 --distribution-type bin" >&2
  exit 1
fi
exec java ${JAVA_OPTS:-} ${GRADLE_OPTS:-} -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
