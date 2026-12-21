# Release

## Version

In `app/build.gradle.kts`:

```kotlin
val appVersionName = "1.0.0"
val appVersionCode = 10000
```

Der Workflow berechnet die nächste Version aus den Conventional Commits seit
dem letzten `v*`-Tag (`scripts/next-version.py`). `versionCode` ist immer
`major * 10000 + minor * 100 + patch`.

## Lokal

```bash
./scripts/build-release.sh
```

Ergebnis in `dist/`:

- `*.apk` (Release)
- `*.aab` (Play-Store-Bundle)
- `SHA256SUMS`
- `update.json` (Version, Größe, SHA-256)

## GitHub Release

Tag pushen oder den Workflow `Release` manuell starten:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Der Workflow `release.yml`:

1. baut APK und AAB,
2. erzeugt `CHANGELOG.md` und `changelog.json`,
3. erzeugt ein Patch-Paket `patch-<alt>-to-<neu>.patch` gegen die vorherige
   Release-APK (`scripts/make-patch.py`),
4. trägt es in `update.json` ein (`scripts/add-patch.py`),
5. schreibt `SHA256SUMS` und attestiert die Build-Herkunft,
6. veröffentlicht das GitHub-Release mit allen Dateien.

Die Patch-Kette (`patches` in `update.json`) bleibt über Releases hinweg
erhalten, damit eine alte Installation schrittweise aktualisieren kann.

## Signatur

Secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD`. Ohne Keystore wird nur debug-signiert und gewarnt.

Das Environment `release` verlangt die Freigabe durch den Owner
(`scripts/setup-github.sh --apply`).

## Prüfsummen

```bash
cd dist && sha256sum -c SHA256SUMS
```

## Nightly

`nightly.yml` baut täglich Debug- und Release-APK mit Suffix
`nightly.YYYYMMDD` und veröffentlicht sie als Pre-Release `nightly`.
