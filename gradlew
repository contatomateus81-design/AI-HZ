# Script gradlew para sistemas Unix (compatível com Gradle Wrapper)
#!/usr/bin/env sh

#
# Copyright 2015 the original author or authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
PRG="$0"
while [ -h "$PRG" ] ; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`/"$link"
    fi
done
SAVED="`pwd`"
cd "`dirname \"$PRG\"`" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Use the maximum available, or set MAX_FD to a high value
if [ -n "$MAX_FD" ] ; then
    MAX_FD_LIMIT=`ulimit -H -n`
    if [ $? -eq 0 ] ; then
        if [ -n "$MIN_FD" ] ; then
            MAX_FD=$MIN_FD
        fi
        if [ "$MAX_FD" -gt "$MAX_FD_LIMIT" ] ; then
            MAX_FD=$MAX_FD_LIMIT
        fi
        ulimit -n "$MAX_FD"
    fi
fi

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the java executable
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    if [ -z "$JAVA_VERSION" ] ; then
        JAVA_VERSION=`"$JAVACMD" -version 2>&1 | awk -F '"' '/version/ {print $2}'`
    fi
fi

# Increase the maximum file descriptor limit, if necessary
warning() {
    echo "$@"
}

die() {
    echo
    echo "$@"
    echo
    exit 1
}

# Determine OS
case "`uname`" in
    CYGWIN* | MINGW* | MSYS*)
        cygwin=true
        ;;
    *)
        cygwin=false
        ;;
esac

# For Cygwin/MSYS, shift arguments and switch paths
if $cygwin ; then
    app_home_cygpath=`cygpath -w -path "$APP_HOME"`
    class_path_cygpath=`cygpath -w -path "$CLASSPATH"`
    if [ -n "$JAVA_HOME" ] ; then
        java_home_cygpath=`cygpath -w -path "$JAVA_HOME"`
    fi
    if [ -n "$CYGWIN_JVM_OPTS" ] ; then
        cygwin_jvm_opts=`cygpath -w -path "$CYGWIN_JVM_OPTS"`
    fi
fi

# Determine the primary JAR file
JAR_FILE="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ ! -f "$JAR_FILE" ] ; then
    die "Error: Gradle wrapper JAR not found at $JAR_FILE"
fi

# Execute
exec "$JAVACMD" $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS "-Dorg.gradle.appname=$APP_BASE_NAME" -classpath "$JAR_FILE" org.gradle.wrapper.GradleWrapperMain "$@"
