#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only
set -eu
cd "$(dirname "$0")"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac -encoding UTF-8 -d "$classes" app/src/direct/java/me/pdiablo/poker/test/AndroidRelease.java tests/AndroidReleaseTest.java
java -cp "$classes" me.pdiablo.poker.test.AndroidReleaseTest
