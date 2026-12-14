#!/usr/bin/env bash
# Stage the same Distant Horizons release used for compilation for optional benchmark runs.
set -eu
cd "$(dirname "$0")/../.."
case "${OSTYPE:-}" in
	msys*|cygwin*|win32*) exec ./gradlew.bat :common:stageLod ;;
	*) exec bash ./gradlew :common:stageLod ;;
esac
