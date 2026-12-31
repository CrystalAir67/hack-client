# Novaris Donut Client

A Fabric client-side Minecraft project for Minecraft Java Edition **26.2**.

## Project layout

- `src/main/java` — Fabric client mod source.
- `src/main/resources` — mod metadata and assets.
- `dashboard/` — standalone desktop dashboard (separate application).
- `build.gradle` — Fabric Loom build configuration.

## Build

Requires **JDK 25** and **Gradle 9.6 or newer**.

On Windows, after the Gradle wrapper is added:

```powershell
.gradlew.bat build
```

The mod JAR will be in `build/libs/`.

## Current status

Initial project scaffold. Features will be implemented incrementally and should only automate actions permitted by the server's rules. No anti-cheat bypasses or access to protected/private areas are included.
