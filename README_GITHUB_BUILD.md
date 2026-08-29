# NexusAI — GitHub Actions plugin build

This repository is intentionally laid out as a standalone Gradle plugin repository.

Repository root:
- `.github/workflows/build-plugin.yml`
- `src/main/java/...`
- `src/main/resources/plugin.yml`
- `build.gradle.kts`
- `settings.gradle.kts`

The GitHub workflow installs Java 21 and Gradle automatically, then builds the Paper 1.21.11 plugin.

## Build on GitHub

1. Create a new GitHub repository.
2. Upload the contents of this folder to the repository root. Do **not** create an extra `plugin/` folder around them.
3. Commit/push to `main`.
4. Open **Actions** → **Build NexusAI Plugin**.
5. Open the successful workflow run.
6. Download the `NexusAI-Paper-1.21.11` artifact.
7. Extract it and put the `.jar` into your Paper server's `plugins` folder.

No Gradle installation is required on the user's PC for this GitHub build.
