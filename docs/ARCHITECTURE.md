# Architektur

## App

- Sprache: Kotlin
- Oberfläche: Jetpack Compose (Material 3)
- Paket: `at.libmatti.netflixed`
- Quellcode: `MainActivity.kt` (Compose-UI), `VersionUtil.kt` (Label, Ziel des Morphe-Patches)
- `VersionUtil.kt` nutzt `@file:JvmName("VersionUtil")`, damit der Bytecode
  `Lat/libmatti/netflixed/VersionUtil;->getLabel()Ljava/lang/String;` lautet.
- `compileSdk = 36`, `minSdk = 28`, `targetSdk = 36`
- Build-Typen: `debug`, `release`, `playstore`

## Morphe-Patch

Das Patch-Repo `mattiasploesch-cpu/mattis-patches` enthält den Beispiel-Patch
`Example Patch`. Er findet `Lat/libmatti/netflixed/VersionUtil;->getLabel()`
per Fingerprint und ruft stattdessen
`Lat/libmatti/netflixed/morphe/NetflixedExtension;->label()` aus der
Java-Extension auf. Kompatibel mit Version `1.0.0`.

## Build

- Gradle Wrapper: siehe `gradle/wrapper/gradle-wrapper.properties`
- Daemon-JVM: `gradle/gradle-daemon-jvm.properties` (Toolchain 21)
- Abhängigkeiten: `gradle/libs.versions.toml`
- Wiederverwendbarer Build-Workflow: `mattiasploesch-cpu/buildscripts`

## Skripte

| Skript | Aufgabe |
| --- | --- |
| `scripts/build-release.sh` | APK/AAB sammeln, `update.json` und `SHA256SUMS` |
| `scripts/build-nightly.sh` | Debug- und Release-APK mit Nightly-Suffix |
| `scripts/next-version.py` | SemVer + versionCode aus Commits |
| `scripts/changelog.py` | `CHANGELOG.md` und `changelog.json` |
| `scripts/make-patch.py` | Delta-Patch zwischen zwei APKs |
| `scripts/add-patch.py` | Patch in `update.json` eintragen |
| `scripts/setup-github.sh` | Rollen, Rulesets, Environment, Repo-Einstellungen |
| `scripts/audit-access.sh` | Abweichungen gegen die Access-Policy prüfen |

## Patch-Format

`make-patch.py` erzeugt eine Datei mit Magic `NETFLIXEDPATCH1`:

```
magic | Länge des JSON-Headers (uint32 BE) | JSON-Header | zlib(Opcode-Liste)
0x01 COPY: alter Offset, Länge
0x02 ADD:  Länge, Rohdaten
```

Der Header enthält Quell- und Ziel-Hashes, Größen und Versionen. Die Datei
wird als Release-Asset veröffentlicht und in `update.json` verlinkt.
