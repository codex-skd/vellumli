# Vellumli (1.21.1 / Forge) — Changelog

Branch `minecraft/1.21.1/forge-52.1.21/production`.

## [0.0.0-beta.2] - 2026-12-18

### Added

- **Capa de compatibilidad con Patchouli** (portada de la línea NeoForge 1.21.1): lectura de libros en formato Patchouli (`data/<ns>/patchouli_books/`, con `vellumli_books` con prioridad si el id coincide) y alias de tipos `patchouli:` (páginas, componentes de plantilla, texturas, modelo y sonidos) a `vellumli:`.
- **Ítem alias `patchouli:guide_book` y componente `patchouli:book`**, solo cuando no está el Patchouli real. Modelo `assets/patchouli/models/item/guide_book.json`, propiedad `completion`, subtipos de JEI y clave de idioma `item.patchouli.guide_book`.
- **Mod id `patchouli` en el jar** (segundo `[[mods]]` en `mods.toml`, versión `26.1-94`) y `vazkii.patchouli.api.PatchouliAPI` (`isStub`, `setConfigFlag`, `getConfigFlag`, `openBookGUI`, `getBookStack`) reenviando a Vellumli.
- **Incompatible con el Patchouli real** (mismo mod id): `RELATIONS=patchouli:incompatible` en `docs/curseforge/project.env`.

## [0.0.0-beta.1] - 2026-11-09

### Changed

- Ported from NeoForge 1.21.1 (21.1.259, NeoGradle/moddev) to **Forge 52.1.21** (ForgeGradle 6, Parchment 2024.11.17, Sponge Mixin Gradle 0.7).
- Replaced NeoForge metadata (`neoforge.mods.toml` template) with Forge `META-INF/mods.toml`; updated `pack.mcmeta` to pack_format 34.
- Replaced the `com.skd.vellumli.neoforge` loader layer with `com.skd.vellumli.forge` implementing the SPI abstractions (`IXplatAbstractions`, `IClientXplatAbstractions`); updated `META-INF/services`.
- Ported entrypoints, mod/game bus events, registrations (items, sound events, data components, criterion trigger), lectern/book interaction, server-start reload, commands, client tick/render/tooltip/network hooks, creative tab population, and model events (book model, `completion` item property) to Forge APIs.
- Replaced NeoForge payload networking with a Forge `SimpleChannel` for `MessageOpenBookGui` and `MessageReloadBookContents` (same data).
- Rebased `BookDrawScreenEvent`/`BookContentsReloadEvent` onto Forge's event bus `Event`.
- Replaced NeoForge `ModConfigSpec` (client) with Forge `ForgeConfigSpec`, feeding the cross-platform `VellumliConfig`.
- JEI remains an optional, non-bundled compile-time dependency (`jei-1.21.1-forge` 19.70.0.469, transitive=false).
- Data components remain vanilla (1.21.1); the 8 existing mixins are kept (configured via Mixin Gradle / manifest).

### Notes

- Not built/verified in this environment (operator builds). See the port report for uncertain API mappings (RenderFrameEvent/RenderTooltipEvent packages, creative-tab population, SimpleChannel API shape on Forge 52.1.x).

## Previous (NeoForge 1.21.1 line)

## [1.0.5] - 2026-10-30

### Changed

- CurseForge variables moved to `docs/curseforge/project.env` (env format). Generic docs centralized in `codex-docs/reference/CURSEFORGE.md`. No mod changes; exempt from CurseForge upload.

## [1.0.4] - 2026-10-29

### Changed

- CurseForge tokens read from environment variables. No mod changes; exempt from CurseForge upload.

## [1.0.3]

### Changed

- NeoForge bumped 21.1.249 -> 21.1.259. No API changes.

## [1.0.2] - 2026-10-09

### Added

- Two-line entries in the index (slot-based pagination) and `strip_entry_numbering` (book.json).

## [1.0.1] - 2026-10-08

- Fix release for Minecraft 1.21.1 / NeoForge 21.1.249.
