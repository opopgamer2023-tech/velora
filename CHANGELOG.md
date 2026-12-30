# Changelog

## 0.2.0 - 2026-12-30 (preview, no GitHub Release)

### Added
- Music menu: library, search results, playlists placeholder, navigation.
- Commands: `search`, `random`, `next`, `stop`, `personal`, `shared`, `add` (link check only).
- Song library in `config.yml` (test entries without audio).
- Personal and shared song choice.
- Permissions `velora.search`, `velora.manage`, `velora.reload`, `velora.shared.control`.
- Safe reload: a broken `config.yml` no longer replaces working settings.
- Automated tests, run by GitHub on every change.

### Changed
- `/music` now opens the menu for players. `/music help` still shows help.
- `velora.admin` now includes the new staff permissions.

### Not included
- Audio, pause, resume, saved playlists, adding songs from links, Bedrock testing.

## 0.1.0 - 2026-12-28

- First preview: `/music`, `help`, `version`, `reload`. Tested in-game.
