#!/usr/bin/env bash
# Checks the release preconditions, then runs JReleaser: --dry-run stages, signs and verifies locally, --release deploys to Maven Central and creates the GitHub release.
set -euo pipefail

mode="${1:?usage: publish.sh --dry-run | --release}"
jreleaser_config="$HOME/.jreleaser/config.properties"
required_keys=(JRELEASER_GITHUB_TOKEN JRELEASER_MAVENCENTRAL_USERNAME JRELEASER_GPG_KEYNAME)

repository_root="$(git rev-parse --show-toplevel)"
cd "$repository_root"

fail() {
    echo "Not ready: $1" >&2
    exit 1
}

check_credentials() {
    [[ -f "$jreleaser_config" ]] || fail "$jreleaser_config is missing."
    [[ "$(stat -c '%a' "$jreleaser_config")" == "600" ]] || fail "$jreleaser_config must have mode 600 (chmod 600 $jreleaser_config)."

    local key
    for key in "${required_keys[@]}"; do
        grep -q "^$key=." "$jreleaser_config" || fail "$key is not set in $jreleaser_config."
    done
    grep -qE '^JRELEASER_MAVENCENTRAL_(PASSWORD|TOKEN)=.' "$jreleaser_config" \
        || fail "JRELEASER_MAVENCENTRAL_PASSWORD is not set in $jreleaser_config."
}

check_branch_is_pushed() {
    [[ -z "$(git status --porcelain)" ]] || fail "the working tree has uncommitted changes."
    [[ "$(git branch --show-current)" == "main" ]] || fail "the release runs from main."

    git fetch -q origin main
    [[ "$(git rev-parse HEAD)" == "$(git rev-parse origin/main)" ]] \
        || fail "main and origin/main differ; JReleaser tags the commit on GitHub, so push it first."
}

# JReleaser tags locally with an annotated tag while GitHub creates a lightweight one, so replace the local tags with the GitHub ones.
sync_tags_with_github() {
    git fetch -q --tags --force origin
}

check_credentials

case "$mode" in
    --dry-run)
        ./gradlew clean jreleaserFullRelease --dryrun
        ;;
    --release)
        check_branch_is_pushed
        ./gradlew clean jreleaserFullRelease
        sync_tags_with_github
        ;;
    *)
        fail "unknown mode $mode; use --dry-run or --release."
        ;;
esac
