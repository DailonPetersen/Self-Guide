#!/bin/sh

APP_HOME="$(cd "$(dirname "$0")" && pwd)"
APP_NAME="gradlew"
GRADLE_OPTS=""

exec java -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"