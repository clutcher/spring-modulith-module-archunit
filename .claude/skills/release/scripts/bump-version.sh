#!/usr/bin/env bash
# Sets the project version in build.gradle.kts and the install coordinates in README.md, then commits both.
set -euo pipefail

new_version="${1:?usage: bump-version.sh NEW_VERSION}"
repository_root="$(git rev-parse --show-toplevel)"
cd "$repository_root"

current_version="$(grep -oP '^\s*version = "\K[^"]+' build.gradle.kts)"
if [[ "$current_version" == "$new_version" ]]; then
    echo "The version is already $new_version." >&2
    exit 1
fi

sed -i "s/^\(\s*version = \)\"$current_version\"/\1\"$new_version\"/" build.gradle.kts
sed -i "s/\(spring-modulith-module-archunit[a-z-]*:\)$current_version\"/\1$new_version\"/; s|<version>$current_version</version>|<version>$new_version</version>|" README.md

git add build.gradle.kts README.md
git commit -q -m "build: increase version to $new_version"
echo "Version $current_version -> $new_version committed as $(git rev-parse --short HEAD)."
