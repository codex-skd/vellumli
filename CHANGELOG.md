# Changelog — Vellumli


## [0.0.0-beta.6] - 2026-12-18

### Added

- **Capa de compatibilidad con Patchouli (mod id `patchouli`)**: el jar declara también el mod `patchouli` (versión `26.1-94`) y lleva `vazkii.patchouli.api.PatchouliAPI` (`isStub`, `setConfigFlag`, `getConfigFlag`, `openBookGUI`, `getBookStack`, reenviados a Vellumli). Así los mods que exigen, comprueban o llaman a Patchouli (Apotheosis, Forja Abandonada…) funcionan sin instalarlo. Mismo patrón que la capa de Curios de Regalia Slots API. **No se puede usar junto al Patchouli real** (mismo mod id): instalar uno u otro.

## [0.0.0-beta.5] - 2026-12-18

### Fix

- **Alias `patchouli:guide_book` sin modelo**: se añade `assets/patchouli/items/guide_book.json`, así el ítem alias se ve como el libro de Vellumli (antes el log avisaba de modelo ausente).
- **Alias desactivado con un mod `patchouli` que no es el real**: el alias del ítem y del componente `patchouli:book` solo se desactiva si está el Patchouli real (se detecta por `PatchouliItems`), no con un sustituto que use el mismo id. Sin esto, las recetas que dan `patchouli:guide_book` fallaban con "Objeto desconocido".

## [0.0.0-beta.4] - 2026-12-18

### Added

- **Alias `patchouli:guide_book` y componente `patchouli:book`** (solo si Patchouli no está instalado): para que las recetas de otros mods que dan ese ítem funcionen sin Patchouli. El ítem usa el mismo modelo que el libro de Vellumli y no aparece en las pestañas creativas.

- Incluye lo de `0.0.0-beta.3` (que no se publicó en CurseForge): compatibilidad con libros de Patchouli, ver abajo.

## [0.0.0-beta.3] - 2026-12-17

### Added

- **Compatibilidad con libros de Patchouli**: Vellumli también descubre y muestra libros en el formato original de Patchouli (`data/<modid>/patchouli_books/<libro>/book.json` y contenido en `assets/<modid>/patchouli_books/`), así que funcionan sin tener Patchouli instalado. Si el mismo libro existe en `vellumli_books` y `patchouli_books`, gana `vellumli_books`. Los tipos de página `patchouli:*` y los ids `patchouli:` de `book_texture`/`model` se resuelven como sus equivalentes `vellumli:*`.

## [0.0.0-beta.2] - 2026-12-02

### Fix

- **Clave del icono obsoleta**: `neoforge.mods.toml` usa `iconFile` en lugar de `logoFile` (obsoleta), así NeoForge ya no muestra el aviso de deprecación al cargar el mod. Mismo fix que la línea 26.2 (commit `8a8d53f`). Sin cambios de juego.

## [0.0.0-beta.1] - 2026-11-10

### Added

- NeoForge 26.1.2 build of Vellumli (Java 25), ported from the existing NeoForge sources: loader package, networking, config, mixins and metadata for NeoForge.
- Optional JEI integration (searchable books) is included.

## [Unreleased]

### Changed

- **Port to Minecraft 26.1.2 / NeoForge 26.1.2.78**: retargeted the mod from Minecraft 26.2 to 26.1.2, aligning build, metadata and workflow with the 26.1.2 toolchain (Java 25, moddev 2.0.141). JEI resolved from Maven (compileOnly + localRuntime, 29.12.0.39) instead of the bundled 26.2 jar.

### Fix

- **CI**: `PUBLIC_OPTIONAL` vuelve a `"LICENSE NOTICE libs/"` en `.gitlab-ci.yml`, deshaciendo el commit `ci: publish optional public wiki paths`. La allowlist anterior incluía `wiki/ mkdocs.yml .github/`, que podía publicar la wiki privada y los workflows del repositorio en el snapshot público. La wiki no se publica por CI: vive en los repos `.wiki.git` de GitLab y GitHub.

## [1.2.2] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.2.1] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.2.0] - 2026-08-21

### Feature

- **Integración opcional con JEI**: se registra un `ISubtypeInterpreter` para `vellumli:guide_book` basado en el componente `vellumli:book`, de forma que JEI trata el libro de cada mod (p. ej. `workhand_tools:workhand_guide`) como un ingrediente distinto y buscable con su propio nombre, en vez de colapsar todos los libros Vellumli en una única entrada no buscable.

### Fix

- **Eliminado el "Vellumli Demo Book" incluido por defecto**: era contenido de desarrollo/ejemplo (id `vellumli:demo`) que no debía llegar a los jugadores; aparecía en el inventario creativo y en JEI de cualquier partida.

## [1.1.0] - 2026-08-19

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.45-beta a 26.2.0.57.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `vellumli-26.2-neoforge-26.2.0.57-1.1.0.jar`.
- **Documentación del workflow**: actualizada `docs/WORKFLOW_VELLUMLI_26-2.md` para reflejar la nueva rama de trabajo.

## [1.0.2] - 2026-08-18

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.37-beta a 26.2.0.45-beta.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `vellumli-26.2-neoforge-26.2.0.45-beta-1.0.2.jar`.
- **Documentación del workflow**: actualizada `docs/WORKFLOW_VELLUMLI_26-2.md` para reflejar la nueva rama de trabajo.


## [1.0.1] - 2026-08-12

### Change

- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `vellumli-26.2-neoforge-26.2.0.37-beta-1.0.1.jar` (se añade la versión de cargador/NeoForge al nombre del archivo). Empaquetado y documentación; sin cambios de funcionalidad.

## [1.0.0] - 2026-08-10

### Release

- **Primera release estable.** Port completo y estable del motor de libros de Patchouli (Vazkii, williewillus) a Vellumli para NeoForge 26.2, bajo el package `com.skd.vellumli` y namespace `vellumli:`. Verificado en cliente y servidor sin errores de carga.

## [0.0.0-beta.3] - 2026-08-05

### Change

- **Recompilado contra NeoForge `26.2.0.37-beta`**: bump de `neo_version` en `gradle.properties` (`26.2.0.32-beta` -> `26.2.0.37-beta`). Verificado con `runServer` (arranque sin errores).

## 0.0.0-beta.2

- **Fix**: resolved all NeoForge 26.1→26.2 API breakage found while porting Patchouli (`Minecraft.screen` → `Minecraft.gui.screen()`, `advancements.criterion` → `advancements.predicates`/`predicates.entity`, `getToastManager()` → `gui.toastManager()`, removed `Minecraft.UNIFORM_FONT` constant usage, dropped the `AccessorMultiBufferSource` mixin targeting a class removed from the 26.2 rendering pipeline). `./gradlew build` now succeeds.
- **Fix**: `build.gradle` packaged `neoforge.mods.toml` unprocessed (wrong template source path inherited from `mod_template`) — the mod would not have loaded at all. Fixed, and verified the mod now loads cleanly in a real client (`./gradlew runClient`), including the data-driven demo book (`BookContentResourceListenerLoader preloaded 9 jsons`).
- **Fix**: JAR naming now follows the workflow convention (`vellumli-26.2-neoforge-<version>.jar`).
- Added the mod icon (`assets/vellumli/icon.png`).

## 0.0.0-beta.1

- **Initial project structure.** Repository scaffolding for Vellumli, a fork of Patchouli (Vazkii, williewillus) for Minecraft 26.2 / NeoForge, licensed CC BY-NC-SA 3.0.
- Project setup only — the in-game book/documentation engine port is still in progress.
