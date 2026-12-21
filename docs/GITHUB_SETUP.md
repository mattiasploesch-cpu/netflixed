# GitHub-Einrichtung

## Rechte und Rulesets

Quelle der Wahrheit ist [`.github/access-policy.json`](../.github/access-policy.json).
Die Regeln stehen in [`.github/GOVERNANCE.md`](../.github/GOVERNANCE.md) und
[`.github/ACCESS_CONTROL.md`](../.github/ACCESS_CONTROL.md).

```bash
# 1. Plan ansehen (ändert nichts)
./scripts/setup-github.sh

# 2. Anwenden (angemeldeter Account muss Admin sein)
./scripts/setup-github.sh --apply

# 3. Prüfen
./scripts/audit-access.sh
```

Das Skript setzt:

- Squash-only-Merges, Löschen des Branches nach Merge, Auto-Merge,
- Issues und Discussions,
- Vulnerability Alerts,
- Workflow-Token auf `read` (keine PR-Freigabe durch Actions),
- Environment `release` ohne Required Reviewer und ohne Branch-Policy
  (Tag-Push startet das Release automatisch),
- die Rulesets aus `.github/rulesets/`.

Standard ist **Dry-Run**. `--prune` entfernt Collaborators, die nicht in der
Policy stehen; ohne den Schalter wird nur gewarnt.

## Secrets

| Secret | Bedeutung |
| --- | --- |
| `KEYSTORE_BASE64` | Base64 des Release-Keystores (`keystore/release.jks`) |
| `KEYSTORE_PASSWORD` | Passwort des Keystores |
| `KEY_ALIAS` | Alias des Signierschlüssels |
| `KEY_PASSWORD` | Passwort des Schlüssels |
| `ACCESS_AUDIT_TOKEN` | Fine-grained PAT mit Administration: Read für Audit |

## Labels

`.github/labels.yml` wird durch `label-sync.yml` auf `main` automatisch
synchronisiert.

## Reusable Workflows

Alle Workflows liegen zentral im Repo `mattiasploesch-cpu/buildscripts`.
Die Workflows in `netflixed/.github/workflows/` sind nur Aufrufer mit
Trigger, `permissions`, `with:` und `secrets: inherit`:

```yaml
uses: mattiasploesch-cpu/buildscripts/.github/workflows/release.yml@main
```

`build.yml` und `pr-checks.yml` nutzen
`mattiasploesch-cpu/buildscripts/.github/workflows/android_app.yml@main`.

## Release-Tags

| Tag | Ergebnis |
| --- | --- |
| `vX.Y.Z` (auch `vX.Y.Z.W`) | normales Release (`make_latest = true`) |
| `vX.Y.Z-dev*` (z. B. `v1.2.3-dev.1`) | Vorabrelease (`prerelease = true`) |
