# Workflows

| Workflow | Auslöser | Aufgabe |
| --- | --- | --- |
| `build.yml` | Push auf `main`, manuell | Build & Lint über `mattiasploesch-cpu/buildscripts` |
| `pr-checks.yml` | Pull Request | Conventional-Commits-Titel + Build & Lint |
| `release.yml` | Tag `v*`, manuell | Signiertes Release, Changelog, Patches, Assets (Tag `vX.Y.Z` normal, `vX.Y.Z-dev*` Prerelease) |
| `nightly.yml` | täglich 02:00 UTC, manuell | Nightly-Pre-Release |
| `wrapper-validation.yml` | Push, PR, manuell | Gradle-Wrapper prüfen (Pflicht-Check) |
| `pr-labeler.yml` | PR | Labels nach geänderten Pfaden |
| `label-sync.yml` | Push auf `main` | Labels aus `.github/labels.yml` |
| `version-preview.yml` | PR | Kommentar mit nächster Version |
| `codeql.yml` | Push, PR, wöchentlich | CodeQL für Kotlin |
| `dependency-review.yml` | PR | Abhängigkeiten prüfen |
| `scorecard.yml` | Push, wöchentlich | OpenSSF Scorecard |
| `access-audit.yml` | wöchentlich, manuell | Rechte-Audit gegen Policy |
| `stale.yml`, `lock-threads.yml` | täglich | Inaktive Issues/PRs pflegen |
| `welcome.yml`, `auto-assign.yml`, `pr-size.yml` | Events | Beitragende unterstützen |

Alle Einträge sind Aufrufer (`uses: mattiasploesch-cpu/buildscripts/.github/workflows/<name>.yml@main`).
Die Schritte liegen im Repo `mattiasploesch-cpu/buildscripts`.

## Lokale Prüfungen

```bash
python3 scripts/next-version.py --format json
python3 scripts/changelog.py --version 1.0.0
./scripts/build-release.sh
./scripts/setup-github.sh
```
