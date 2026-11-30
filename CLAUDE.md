# CLAUDE.md

ArchUnit rules that check the inside of Spring Modulith modules built as hexagonal architecture. README.md describes the rules, the rule groups, the properties and the public API; read it before changing a rule.

## Modules

- `spring-modulith-module-archunit`: the rules and the verification service, itself a hexagonal module (`rules/app/api`, `rules/app/spi`, `rules/app/domain`, `rules/out/spring`).
- `spring-modulith-module-archunit-starter`: the Spring Boot auto-configuration that wires the settings, the toggles, the rule registry and the verifier.

## Build

```bash
./gradlew build
```

Gradle runs on any current JDK; the toolchain compiles to Java 17, the minimum for consumers, so keep the code to Java 17 language features.

## Adding or changing a rule

1. Put the rule in the library of its group, so the README table and the code stay in 1 place per group:
    - `HexagonalArchitectureRulesLibrary` for `LAYER`, `PACKAGE_STRUCTURE` and `DEV_STANDARDS`, a rule scoped to a package of `HexagonalArchitectureSettings`;
    - `CodeConventionsRulesLibrary` for `CODE_CONVENTIONS`, a rule for every class of a module.
2. Register it in `allRules()` of that library with a kebab-case ID, which is also its toggle key.
3. Read every package from `HexagonalArchitectureSettings`, and add a new package as an abstract method there with its default in `HexagonalPackageSettingsUsingSpringProperties`, so every package stays configurable through properties.
4. Add a module under `src/test/java/.../examples/hexagonal/invalid/<caseName>/` that breaks only this rule, with an `app/api/ApiForResolvingModuleAsHexagonalArchitecture` interface, and a test in `HexagonalInvalidExamplesTest` that asserts on the violation message. An example that breaks a rule of an earlier group hides the rule under test, because the groups fail one after another.
5. Keep `examples/hexagonal/valid` passing, and update the rule tables and the properties in README.md.

The library checks itself with its own rules in `ApplicationModulesTests`, so a new rule also applies to the library code.

## Release

Release with the `release` skill in `.claude/skills/release`, which bumps the version, dry-runs JReleaser and then deploys to Maven Central and GitHub. JReleaser reads every credential from `~/.jreleaser/config.properties` and signs with the local `gpg` key, so keep credentials out of `build.gradle.kts` and never read the values of that file.

## Commits

Conventional commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `build:`): the release changelog is generated from them.
