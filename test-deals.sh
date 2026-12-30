#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only
set -eu
cd "$(dirname "$0")"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac -encoding UTF-8 -d "$classes" app/src/fdroid/java/me/pdiablo/poker/Deal.java tests/DealTest.java
java -cp "$classes" me.pdiablo.poker.DealTest
