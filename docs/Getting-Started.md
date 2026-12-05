# Getting Started

## Dependencies

All modules are published under the `io.github.jsenml` group and share one version. Add a backend of every
representation you need. A backend brings its API modules (`jsenml-api` and `jsenml-json`, or `jsenml-cbor`) with it.

The modules are published to GitHub Packages, not to Maven Central. GitHub requires a personal access token with
`read:packages` to download from it, even for public packages.

Gradle (Kotlin DSL):

```kotlin
repositories {
    mavenCentral()
    maven("https://maven.pkg.github.com/jsenml/jsenml") {
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
            password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("io.github.jsenml:jsenml-json-jackson:<version>")
}
```

Maven, with the repository in `pom.xml` and the token in `~/.m2/settings.xml` under a server with the same `id`:

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/jsenml/jsenml</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.github.jsenml</groupId>
        <artifactId>jsenml-json-jackson</artifactId>
        <version>${jsenml.version}</version>
    </dependency>
</dependencies>
```

Use the same version for every JSenML module in a project.

## Choosing backends

Pick one backend per representation, matching the serialization library your application already uses:

- **SenML JSON:**
  - `jsenml-json-jackson` (Jackson 3);
  - `jsenml-json-jackson2` (Jackson 2);
  - `jsenml-json-gson` (Gson).
- **SenML CBOR:**
  - `jsenml-cbor-jackson` (Jackson 3);
  - `jsenml-cbor-jackson2` (Jackson 2).

Add `jsenml-kotlin` for the Kotlin DSL, or `jsenml-spring-boot-starter` to integrate with Boot's mappers - see
[Kotlin](./Kotlin.md) and [Spring Boot](./Spring-Boot.md). The full list is in [Modules](./Modules.md).

## First pack

Build a pack, encode it and decode it back:

```java
SenmlPack pack =
    SenmlPack.of(
        SenmlRecord.builder()
            .baseName("urn:dev:ow:10e2073a01080063:")
            .name("voltage")
            .unit("V")
            .value(120.1)
            .build(),
        SenmlRecord.builder()
            .name("current")
            .unit("A")
            .value(1.2)
            .build());

String json = SenmlJson.toJson(pack);
// [{"bn":"urn:dev:ow:10e2073a01080063:","n":"voltage","u":"V","v":120.1},{"n":"current","u":"A","v":1.2}]

SenmlPack decoded = SenmlJson.fromJson(json);
```

Received packs usually carry base fields and relative times. Resolve them before use - it applies base fields,
converts times to absolute ones and validates every record:

```java
SenmlPack resolved = decoded.resolve();

for (SenmlRecord record : resolved) {
    // urn:dev:ow:10e2073a01080063:voltage V 120.1, then urn:dev:ow:10e2073a01080063:current A 1.2
    System.out.println(record.getName() + " " + record.getUnit() + " " + record.getValue());
}
```

See [Resolution](./Resolution.md) for the rules and [Codecs and Backends](./Codecs-and-Backends.md) for codecs,
streams and your own mappers.

## Other representations

CBOR has its own entry point, available only when its module is on the classpath:

```java
byte[] cbor = SenmlCbor.toCbor(pack);
SenmlPack fromCbor = SenmlCbor.fromCbor(cbor);
```

A representation whose module is missing cannot be used by mistake: its entry point does not compile.
