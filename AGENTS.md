# AGENTS.md

Guidance for AI coding agents (and humans) working in this repository.
`CLAUDE.md` imports this file, so put shared guidance here.

## What this is

WesterosPaths lets the WesterosCraft server lay out story paths (for example
a character's journey through the books) that players follow as animated
particle trails. It is a fork of ArdaCraft's ArdaPaths, set up for Westeros.
Mod id `westerospaths`; runs on client and server.

How it works:

- **Path Marker** blocks (`mc/blocks/PathMarkerBlock`, block entity
  `PathMarkerBlockEntity`) are linked into paths and chapters. Each marker can
  show a proximity message. Editors link and configure markers in screens
  opened with the marker item (Ctrl + Use).
- The **Pathfinder** item (`mc/items/PathRevealerItem`) opens a screen where a
  player picks a book, path and chapter to follow; the client draws the trail
  (`mc/particles`, `mc/sounds`).
- Path, chapter and colour data are server config in
  `config/westeros-paths/server.json` (`core/data/config`), synced to clients
  with custom packets (`core/networking`).
- Editing needs the LuckPerms permission `westerospaths.edit`
  (`core/PermissionHelper`). "Return to Chapter Start" uses HuskHomes warps
  (`core/executors/WarpExecutor`). Both are compile-only dependencies that
  the server must provide.
- Yarn mappings. Version: `mod_version` in `gradle.properties`. The
  `fabric.mod.json` repo link (`jakep/westerospaths`) is out of date.

## Docs and links

Read these before changing behaviour:

- `README.md` in this repo: the marker, chapter and Pathfinder screens and the
  `server.json` format.
- Player guide on WesterosCraft: https://westeroscraft.com/docs/modpack/westerospaths
- Modrinth: https://modrinth.com/mod/westeros-paths
- Upstream ArdaPaths: https://github.com/ArdaCraft/ArdaPaths
  (WesterosCraft's fork of it: https://github.com/WesterosCraft/ArdaPaths)
- HuskHomes docs and API: https://william278.net/docs/huskhomes,
  https://william278.net/docs/huskhomes/api
- LuckPerms API: https://luckperms.net/wiki/Developer-API
- Fabric docs for 1.21.1: https://docs.fabricmc.net/1.21.1/develop/

Neither this repo nor ArdaPaths has a GitHub wiki.

## Working rules

- Work on branch `fabric-1.21.1` of github.com/WesterosCraft/WesterosPaths
  (`origin`). Ask Jacob before pushing.
- Bump the version on every change, dependency bumps included. Never reuse a
  released version.
- Test on the local dev server before any release. Marker block entities and
  `server.json` hold live path data: keep old data loading.
