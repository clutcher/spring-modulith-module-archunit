---
name: release
description: Release a new version of the library to Maven Central and GitHub with JReleaser. Use when the user asks to release, publish, deploy or cut a version, or to bump the version for a release.
---

# Release

JReleaser deploys both modules to Maven Central, signs them with the local `gpg` key and creates the GitHub release with a changelog built from the conventional commits since the last tag.

## Credentials

JReleaser reads every credential from `~/.jreleaser/config.properties`, outside the repository, so no secret ever enters the build script, the shell history or this conversation. Never print, read or copy the values of that file: `publish.sh` checks only that the keys are present. Where a key is missing, tell the user which key to add and let them add it.

## Steps

1. Check README.md against the code of the release, because the README is the only documentation consumers read: every rule ID and group in the tables matches `allRules()` of its library, every property and default matches `HexagonalPackageSettingsUsingSpringProperties` and `ArchRuleToggleSettingsUsingSpringProperties`, and every public type and method it shows exists. Fix each difference in a `docs:` commit before the bump.
2. Agree on the new version with the user, following semantic versioning: a removed or renamed rule, property or public type is a major version, because consumer builds fail on it.
3. Run `.claude/skills/release/scripts/bump-version.sh NEW_VERSION`, which sets the version in `build.gradle.kts` and README.md and commits `build: increase version to NEW_VERSION`.
4. Run `.claude/skills/release/scripts/publish.sh --dry-run`, which builds, stages, signs, checks the POMs against the Maven Central rules and renders the changelog without sending anything. Show the user the changelog from `build/jreleaser/release/CHANGELOG.md`.
5. Ask the user to confirm the release, because a version on Maven Central can never be changed or removed. Then push main.
6. Run `.claude/skills/release/scripts/publish.sh --release`, which checks that main matches origin/main and runs `jreleaserFullRelease`.

Where a step fails, read `build/jreleaser/trace.log`, fix the cause and start again from that step; `publish.sh` cleans the build first, so old signatures in the staging folder never block a new run.
