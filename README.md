# Netflixed

Native Android-App in reinem Java mit dem Paket `at.libmatti.netflixed`.
Oberfläche: klassisches Android-View/XML (`MainActivity.java`, `VersionUtil.java`).

Für Morphe gibt es ein eigenes Patch-Repo:
[mattiasploesch-cpu/mattis-patches](https://github.com/mattiasploesch-cpu/mattis-patches).
Der Beispiel-Patch zielt auf `VersionUtil.getLabel()` und ersetzt den
Rückgabewert per Java-Extension.

Das Repository enthält die komplette GitHub-Infrastruktur:

- **Build & Lint:** `build.yml` ruft den wiederverwendbaren Workflow aus
  `mattiasploesch-cpu/buildscripts/.github/workflows/android_app.yml` auf.
- **PR-Prüfungen:** Conventional-Commits-Titel, Build, Wrapper-Validierung.
- **Release:** `release.yml` baut signiertes APK + Play-AAB, erzeugt
  `update.json`, Changelog und ein `PATCH`-Datei-Paket zwischen zwei Versionen.
- **Nightly:** täglicher Vorab-Build als Pre-Release.
- **Sicherheit:** CodeQL, Dependency Review, OpenSSF Scorecard, Dependabot,
  Access-Audit.
- **GitHub-Setup:** `scripts/setup-github.sh --apply` setzt Rollen, Rulesets,
  Environment und Repo-Einstellungen. Vorher `./scripts/setup-github.sh` als
  Dry-Run ausführen.

## Lokal bauen

Voraussetzungen: JDK 17 oder 21 und Android SDK (`ANDROID_HOME` oder
`local.properties` mit `sdk.dir=...`).

```bash
./gradlew :app:assembleDebug
./scripts/build-release.sh
```

## Version

Basis in `app/build.gradle.kts`:

```kotlin
// app/build.gradle.kts
val appVersionName = "1.0.0"
val appVersionCode = 10000
```

CI überschreibt beides mit `-Pnetflixed.versionName=...` und
`-Pnetflixed.versionCode=...`. Der Bump kommt aus Conventional Commits
(`scripts/next-version.py`).

## Release

```bash
git tag v1.0.0
git push origin v1.0.0
```

`dist/` enthält danach APK, AAB, `update.json`, `CHANGELOG.md`,
`changelog.json`, `SHA256SUMS` und `patch-<alt>-to-<neu>.patch`.

## Signatur

Secrets im Repository: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD`. Ohne Keystore wird nur mit dem Debug-Key signiert und eine
Warnung ausgegeben.

## Dokumentation

- [docs/RELEASE.md](docs/RELEASE.md)
- [docs/GITHUB_SETUP.md](docs/GITHUB_SETUP.md)
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- Allgemeine Anleitungen: Repository `mattiasploesch-cpu/docs`.
