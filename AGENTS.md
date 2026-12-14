# AGENTS.md

Guidance for AI coding agents (and humans) working in this repository.
`CLAUDE.md` imports this file, so put shared guidance here.

## What this is

WesterosPaths lets the WesterosCraft server lay out story paths (for example
a character's journey through the books) that players follow as animated
particle trails. It is WesterosCraft's own mod, based on ArdaCraft's ArdaPaths
and free to differ from it. Mod id `westerospaths`, package
`space.ajcool.westerospaths`; runs on client and server.

Version 2.0 was rebuilt from ArdaPaths `1.21.1` at `8e34308` with its history,
plus newer fixes from ArdaPaths `main`, then renamed.

How it works:

- **Path Marker** blocks (`mc/blocks/PathMarkerBlock`, block entity
  `PathMarkerBlockEntity`) are linked into paths and chapters. Editors open
  `screens/MarkerEditScreen` with the marker item (Ctrl + Use).
- The **Pathfinder** item (`mc/items/PathRevealerItem`) opens
  `screens/PathSelectionScreen`; the client draws the trail
  (`paths/rendering`, `mc/particles`).
- Path, chapter and colour data are server config in
  `config/westeros-paths/server.json` (`core/data/config`), synced to clients
  with custom packets (`core/networking`).
- **Books** (`books/`) is our own code: the book list, filling in missing
  books, and the filter shared by the Pathfinder menu and both editors. The
  rest of the mod only calls into it from small hooks, which keeps upstream
  merges small. Keep new WesterosCraft features in their own package too.
- Editing needs the LuckPerms permission `westerospaths.edit`
  (`core/PermissionHelper`).
- The ArdaRegions and ArdaMaps hooks (`core/consumers`, `stubs/`) are turned
  off, because neither mod has a public 1.21.1 build. To turn one on again, add
  its entrypoint (`arda-regions:api` or `ardamaps:api`) back to
  `fabric.mod.json`; the waypoint setting in the Pathfinder then returns by
  itself. Keep their outside names.
- Mojang mappings (versions before 2.0 used Yarn), Lombok, JUnit. Version:
  `mod_version` in `gradle.properties`.

## Taking changes from ArdaPaths

Upstream is https://github.com/ArdaCraft/ArdaPaths, branches `1.21.1` and
`main` (1.20.1). Cherry-pick or merge, then rename the new parts: package
`ardapaths`, id `ardapaths`, config folder `arda-paths`, display name. The
in-fiction calendar upstream is the Shire one and is not wanted here. License
is CC BY 4.0: keep the credit and the link in README.md and fabric.mod.json.

## Docs and links

- `README.md` in this repo: the screens and the `server.json` format.
- Player guide on WesterosCraft: https://westeroscraft.com/docs/modpack/westerospaths
- Modrinth: https://modrinth.com/mod/westeros-paths
- HuskHomes docs and API: https://william278.net/docs/huskhomes,
  https://william278.net/docs/huskhomes/api
- LuckPerms API: https://luckperms.net/wiki/Developer-API
- Fabric docs for 1.21.1: https://docs.fabricmc.net/1.21.1/develop/

## Working rules

- Release branch is `fabric-1.21.1` of github.com/WesterosCraft/WesterosPaths
  (`origin`). Ask Jacob before pushing.
- Bump the version only when a build is ready to upload to Modrinth, not on
  every change. Never reuse a released version.
- Build with Java 21: `gradlew build` runs the tests and checkstyle.
- Test on a local dev server and look at the screens in a client before any
  release. Marker block entities and `server.json` hold live path data: keep
  old data loading.
