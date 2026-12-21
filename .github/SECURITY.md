# Sicherheit

## Schwachstelle melden

Bitte Sicherheitslücken vertraulich über **Security → Advisories → New
advisory** melden, nicht als öffentliches Issue.

## Grundregeln

- Keine Secrets, Tokens oder Keystores im Repository. Signaturdaten liegen in
  GitHub Secrets.
- Workflow-Token hat nur Leserechte; das Release-Environment verlangt eine
  Freigabe durch den Owner.
- Abhängigkeiten werden durch Dependabot, Dependency Review und CodeQL
  geprüft.
- Releases werden mit `SHA256SUMS` und Build-Provenance-Attestierung
  veröffentlicht.
- Dieses Projekt lädt keine fremden APKs herunter und dekompiliert keine
  urheberrechtlich geschützten Apps.
