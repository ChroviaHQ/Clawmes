#!/usr/bin/env bash
set -euo pipefail

version=${1-}
if [[ ! $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Usage: scripts/release.sh <major.minor.patch>" >&2
    exit 1
fi

cd "$(dirname "$0")/.."

if [[ -n $(git status --porcelain) ]]; then
    echo "Commit or stash your changes before releasing." >&2
    exit 1
fi

perl -pi -e "s/^versionName=.*/versionName=$version/" gradle.properties
git commit -am "Release v$version"
git tag "v$version"
git push origin HEAD "v$version"
