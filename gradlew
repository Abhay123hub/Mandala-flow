#!/bin/sh
#
# Gradle wrapper script for POSIX systems
#

# Attempt to set APP_HOME
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Download Gradle if not present
exec java -jar "$CLASSPATH" "$@"
