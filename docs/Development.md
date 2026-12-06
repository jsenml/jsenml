# Development

## Building

```shell
./gradlew              # default tasks: spotlessApply build
./gradlew build        # compile, test, check formatting, coverage
./gradlew spotlessApply
```

The build uses a JDK 25 toolchain (provisioned by Gradle if missing); the versions are set by `internal.java.toolchain`
and `internal.java.target` in `gradle.properties`. All library sources, main and test, are compiled with `--release 17`,
so tests may not use newer Java APIs. Tests run on the JVM that Gradle itself runs on, so starting Gradle on Java 17, 21
or 25 verifies the library on that runtime - which is what CI does. Examples are built separately and may use newer APIs.

## Project layout

- `build-logic/` - convention plugins (`internal.java-library-convention`, `internal.errorprone-convention`,
  `internal.kover-convention`, `internal.publishing-convention`, `internal.idea-convention`, ...).
- `jsenml-core/`, `jsenml-jackson/`, `jsenml-jackson2/`, `jsenml-gson/`, `jsenml-spring-boot/` - module groups, see
  [Modules](./Modules.md).
- `examples/` - example applications, see [Examples](./Examples.md). Tests of the messaging examples start brokers in
  Testcontainers, so `build` needs Docker.
- `docs/` - these pages.

Versions of all dependencies are in `gradle/libs.versions.toml`.

## Code quality

- **Formatting:** Spotless with google-java-format for Java and ktfmt for Kotlin. Run `spotlessApply` instead of
  formatting by hand; `build` fails on unformatted code.
- **Static analysis:** Error Prone with NullAway. Packages are `@NullMarked` (JSpecify), nullable types are annotated
  explicitly.
- **Coverage:** Kover, aggregated in the root project.
- **Javadoc:** every public type and method is documented, including overrides.

Design and coding rules for contributors (and coding agents) are in [`AGENTS.md`][agents].

## Testing

- JUnit 6 and AssertJ; Java test methods are named `givenX_whenY_thenZ`, Kotlin ones with backticks.
- Shared codec behavior lives in contract tests of the format modules, extended by every backend, see
  [Writing a Backend](./Writing-a-Backend.md).
- Spring Boot autoconfiguration is tested with `ApplicationContextRunner`, HTTP bodies end-to-end with `RestTestClient`
  (Spring MVC) and `WebTestClient` (WebFlux).

## IntelliJ IDEA

Importing the Gradle project creates run configurations: build, format, the example applications and JUnit runs of every
module.

## CI

GitHub Actions:

- `ci.yml` - runs Gradle on Java 17, 21 and 25 (compilation always uses the JDK 25 toolchain, tests run on the Java Gradle runs on) on pushes and pull
  requests to `main` and `release/**` branches, and weekly. Changes in `docs/` alone do not trigger it. Pull requests
  of Dependabot are approved and set to auto-merge (squash) once the build passes.
- `wiki.yml` - publishes `docs/` to the wiki on pushes to `main` that change `docs/`, see below.

Dependabot updates GitHub Actions and direct Gradle dependencies monthly, skipping major versions and the Gradle
wrapper.

## Publishing

Library modules are published to GitHub Packages (`https://maven.pkg.github.com/jsenml/jsenml`) by the `publish` task
of the `internal.publishing-convention` plugin, which reads `GITHUB_ACTOR` and `GITHUB_TOKEN` (a token with
`write:packages`) from the environment. Artifacts are signed when the `sign` property is set, with `SIGNING_KEY` and
`SIGNING_PASSWORD`. Examples are not published.

Releases are made by the manually triggered `release.yml` workflow, which builds with the computed version (`ci.yml`),
publishes the modules, and creates the `v0.Y.Z` tag and the GitHub release. The major version is always 0: the workflow
can bump `patch` or `minor` only.

- On `main` it bumps the highest tag. The first release is `0.0.1` or `0.1.0`.
- Older version lines are patched on `release/0.Y.x` branches, created from the tag of the line. There only `patch` is
  allowed, and only for a line that is released and is not the newest one.
- It refuses to run on other branches, on a commit that is already released, and when a tag already exists.

## Architecture decisions

Decisions not to do something that looks obvious, and why, are recorded in `docs/adr/`:

- [1. Accept any Base Version in resolve][adr-1]
- [2. Keep record order in resolve][adr-2]
- [3. No XML and EXI representations][adr-3]

Read them before proposing one of these changes; if a decision changes, add a new record instead of editing the old one.
Differences from RFC 8428 are listed in [RFC Conformance](./RFC-Conformance.md), keep it up to date.

## Documentation

- `README.md` - a short overview with a few minimal use cases.
- `docs/` - the full documentation, published to the GitHub wiki by the `wiki.yml` workflow: `docs/README.md` becomes
  the wiki's Home page, `_Sidebar.md` and `_Footer.md` its sidebar and footer, and `./Page.md` links are rewritten to
  wiki links. Link files outside `docs/` with absolute GitHub URLs, as the wiki has no access to the repository tree.
- Module group READMEs (`jsenml-core/README.md`, ...) - short summaries shown when browsing the repository.

The sync is one-way: every publish replaces the wiki with `docs/`. Before the first publish, create any page in the
wiki manually, as the wiki's Git repository exists only after that. Update the pages in the same change as the behavior
they describe.

[agents]: https://github.com/jsenml/jsenml/blob/main/AGENTS.md
[adr-1]: https://github.com/jsenml/jsenml/blob/main/docs/adr/0001-accept-any-base-version.md
[adr-2]: https://github.com/jsenml/jsenml/blob/main/docs/adr/0002-keep-record-order-in-resolve.md
[adr-3]: https://github.com/jsenml/jsenml/blob/main/docs/adr/0003-no-xml-and-exi.md
