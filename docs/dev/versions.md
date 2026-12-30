---
title: PriceRadar — Pinned Versions (BETA)
version: 0.2
status: Draft
date: 2026-12-29
owner: Product owner / solo developer, PriceRadar
---

All checks dated **2026-12-29**. Maven Central was not reachable, so Java artifacts were checked against upstream Git tags, build files and Spring Boot's BOM. **No build was run.** DEV-01 confirms that every coordinate resolves.

Source keys: **BOM** = [spring-boot-dependencies 4.1.4](https://raw.githubusercontent.com/spring-projects/spring-boot/v4.1.4/platform/spring-boot-dependencies/build.gradle) and its [gradle.properties](https://raw.githubusercontent.com/spring-projects/spring-boot/v4.1.4/gradle.properties). **IMG** = [Docker official-images library](https://github.com/docker-library/official-images/tree/master/library).

## Required pins

| Component | Pin | Released | Where verified | Note |
|---|---|---|---|---|
| Java (Temurin) | 25.0.5.1+2; `eclipse-temurin:25.0.5.1_2-jre-noble` (build: `-jdk-noble`) | — | IMG `eclipse-temurin` | LTS line |
| Spring Boot | 4.1.4 | 2026-12-18 | [releases](https://github.com/spring-projects/spring-boot/releases); [system requirements](https://raw.githubusercontent.com/spring-projects/spring-boot/v4.1.4/documentation/spring-boot-docs/src/docs/antora/modules/ROOT/pages/system-requirements.adoc): Java 17–27 | Owner decision: 4.1.4 (4.2.1 is newer). OSS support ends 2027-07-31 (third-party reports, e.g. [herodevs](https://www.herodevs.com/blog-posts/spring-boot-4-0-end-of-life); confirm on spring.io) |
| Spring Framework / Security / Jackson | 7.0.12 / 7.1.4 / 3.1.9 | — | BOM | Managed; do not override |
| Spring Cloud (**GA phase only**) | 2025.1.6 | 2026-12-11 | tag `v2025.1.6`; [supported versions](https://github.com/spring-cloud/spring-cloud-release/wiki/Supported-Versions) lists Boot 4.1.x | Not used in BETA |
| Maven | 3.10.3 (`mvnw`; `maven:3.10.3-eclipse-temurin-25-noble`) | 2026-12-07 | tag `maven-3.10.3`; IMG `maven` | Boot itself builds with 3.10.0 |
| PostgreSQL | 16.16; `postgres:16.16-alpine3.25` | 2026-11-09 | tag `REL_16_16`; IMG `postgres` | |
| Redis | 7.2.17; `redis:7.2.17-alpine3.22` | 2026-10-26 | [release notes](https://raw.githubusercontent.com/redis/redis/7.2/00-RELEASENOTES); [COPYING](https://raw.githubusercontent.com/redis/redis/7.2/COPYING) | Do not move to 7.4: [RSALv2/SSPLv1](https://raw.githubusercontent.com/redis/redis/7.4/LICENSE.txt). End date of 7.2 security fixes: not found (verify) |
| Flyway | 12.4.0 (`flyway-core`, `flyway-database-postgresql`) | — | BOM | 13.x exists; stay with the BOM |
| springdoc-openapi | 3.2.0 | 2026-10-24 | [pom](https://raw.githubusercontent.com/springdoc/springdoc-openapi/v3.2.0/pom.xml): built on Boot 4.1.2 | 3.2.1 and later build on Boot 4.2 |
| Resilience4j | 2.4.0, module `resilience4j-spring-boot4` | 2026-03-14 | [settings.gradle](https://raw.githubusercontent.com/resilience4j/resilience4j/v2.4.0/settings.gradle) | Runtime on Boot 4.1.4 not tested; DEV-01 smoke test |
| Testcontainers | 2.0.5 (`testcontainers-postgresql`, `testcontainers-junit-jupiter`) | 2026-04-20 | BOM; [releases](https://github.com/testcontainers/testcontainers-java/releases) | 2.x renamed the artifacts |
| JUnit Jupiter | 6.0.3 | 2026-02-15 | BOM | 6.1.3 exists; stay with the BOM |
| ArchUnit | 1.5.1 | 2026-09-25 | [build.gradle](https://raw.githubusercontent.com/TNG/ArchUnit/v1.5.1/build.gradle): max Java 25 | `archunit-junit5` on JUnit 6: verify; else call ArchUnit from plain tests |
| Spring Modulith | not used | — | [2.1.3 pom](https://raw.githubusercontent.com/spring-projects/spring-modulith/2.1.3/pom.xml): Boot 4.1.3 | Fallback if ArchUnit proves insufficient |
| Node.js | 24.24.0; `node:24.24.0-alpine3.25` | 2026-12-07 | IMG `node`; [schedule](https://raw.githubusercontent.com/nodejs/Release/main/schedule.json): 24 is LTS, ends 2028-04-30 | Build only |
| React, react-dom | 19.3.1 | 2026-10-14 | [npm](https://registry.npmjs.org/react) | |
| Vite | 8.4.3 | 2026-12-14 | [npm](https://registry.npmjs.org/vite) | 8.4.6 skipped: under 14 days old |
| @vitejs/plugin-react | 6.3.1 | 2026-12-02 | [npm](https://registry.npmjs.org/@vitejs%2Fplugin-react) | |
| TypeScript | 6.0.3 | 2026-04-16 | [npm](https://registry.npmjs.org/typescript) | 7.x not chosen: tool compatibility unchecked (ASSUMPTION) |

## Supporting pins

| Component | Pin | Where verified |
|---|---|---|
| Jsoup | 1.24.1 (2026-11-03) | tag `jsoup-1.24.1`; [CHANGES](https://raw.githubusercontent.com/jhy/jsoup/master/CHANGES.md) |
| Caffeine | 3.2.4 | BOM |
| PostgreSQL JDBC | 42.7.15 | BOM |
| Micrometer / Tracing / OpenTelemetry | 1.17.4 / 1.7.4 / 1.62.0 | BOM |
| AssertJ / Mockito | 3.27.7 / 5.23.0 | BOM properties |
| java-uuid-generator | 5.2.0 (2025-12-05) | [repo](https://github.com/cowtowncoder/java-uuid-generator), Apache-2.0; approved as a maintained library; 5.2.1 skipped: under 14 days old |
| Spring Data JDBC / `JdbcClient` | managed by Spring Boot 4.1.4 | BOM |
| Maven compiler / Surefire / Failsafe | 3.15.0 / 3.5.6 / 3.5.6 | BOM; Java 25 build not run |
| JaCoCo | 0.8.15 (2026-06-04) | tag; [changelog](https://www.jacoco.org/jacoco/trunk/doc/changes.html): Java 25 since 0.8.14 |
| Caddy | 2.11.9; `caddy:2.11.9-alpine` | IMG `caddy` |

## Rules
- Pin images by digest at DEV-01 (SEC-037); tags above are not digests.
- Commit `package-lock.json`; use exact versions, no ranges (SEC-036).
- jqwik is dropped (preflight V-15). Property-style tests are JUnit parameterized tests with a fixed random seed.
- Not pinned yet, pinned by the module that first uses them: WireMock, Vitest, AWS SDK, Prometheus, Alertmanager, k6, spectral, gitleaks, Trivy, frontend lint tools.

## Assumptions
- ASSUMPTION: BOM-managed versions beat newer upstream releases, to avoid untested combinations.

## Open questions
- None for versions; see `00-preflight.md` §6.

## DEV-01 pins (Built successfully on Windows with JDK 25.0.5.1 on 2026-12-30.)

| Component | Pin | Where verified |
|---|---|---|
| maven-enforcer-plugin | 3.6.3 (2026-05-15) | BOM; tag `enforcer-3.6.3` |
| extra-enforcer-rules | 1.10.0 (2025-03-31) | tag |
| spotless-maven-plugin | 3.10.0 (2026-08-17), declared only | tag `maven/3.10.0` |
| Maven wrapper | 3.3.4, `only-script` | tag `maven-wrapper-3.3.4` |
| Mailpit | `axllent/mailpit:v1.30.5` | tag `v1.30.5`; image not pulled |
| maven-surefire / failsafe | 3.5.6 (from parent) | BOM |

Image digests (SEC-037) are **not pinned**: no registry access. After the first pull, run `docker image inspect --format '{{index .RepoDigests 0}}' <image>` and replace each tag.
