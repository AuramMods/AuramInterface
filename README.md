# AuramInterface

Forge mod `auraminterface` for Minecraft 1.20.1, Forge 47.4.10 and Java 17. Install it on **both client and server** with AuramCore 1.0.428 or a compatible later Core. Earlier Core jars already contain these classes. Never install them together.

## Ownership

- `client/menu` owns the System, Books, Map, Journal, Skills, Social and Advancements tabs, including shortcuts, transitions, shaders, native readers, Adapt book rendering and FTB screen integration. Optional tabs keep their own availability checks. Adapt still owns the negotiated screen state and skill actions.
- `client/controls` and `client/settings` own bindings, profile import/export, controller input, options, viewport and sound editing. Defaults, pack overrides in `config/auramcontrols.json`, then player overrides in `playercontrols.json` retain their precedence. Keep legacy `options.txt` import, `config/auram/soundconfig.json`, `config/auram-books.json`, and the `key.auram.books` and `key.auram.social` keys compatible.
- Dark Mode Everywhere still loads its saved shader. Interface hides its title and inventory switch and draws JEI's bookmark and lookup history icons brighter under the dark shader. JEI still draws the button surfaces and hover states.
- On macOS, after the window regains focus, Interface cycles GLFW's cursor mode once when gameplay has the mouse grabbed. Setting the same mode again is a no-op in GLFW. Menus, overlays and intentionally released cursors keep their normal behavior.
- `books` owns carried and archived reading, edition matching, discovery, edit validation, starter guide suppression, and the `CarriedGuideOpened` event. Preserve `auram_book_library`, `auram:guide_books`, `auram:carried_books` and `auram:book_library` (protocol 1). The `auram` resource and network namespace is intentional. Use `auraminterface` for Forge subscribers.
- Core calls `JournalGuides.install` with its own `auram/journal-guides.json` stream, reset predicate and skill eligibility policy. Author guides in Core. Interface checks FTB team progress and physical copies; Core keeps progression listeners, registered items, recipes and Patchouli content. Client setup supplies `MenuServices` with Zero/picker callbacks and the optional `MenuMap` implementation. Core retains map data, claim handling and terrain.

Interface does not depend on Core. Avoid split packages: new presentation mixins go under `art.arcane.auram.ui.mixin`. Keep the binary names in `art.arcane.auram.client.menu` that AuramFlow targets: `MenuMotion.draw`, `AdaptBookLayer.draw`, its `target` texture and `AdaptBookAnimation$Frame` fields `x`, `y`, `scale`, `opacity`. See [Adapt presentation hooks](docs/ADAPT_MIXIN_MIGRATION.md) for the mixins checked against the pinned pack jar.

## Build and verify

Run `./gradlew clean build --no-daemon` with a Java 17 toolchain available. The production artifact is `build/libs/AuramInterface-<version>.jar`, reobfuscated with MixinExtras bundled. Do not install the `-dev.jar`. No sibling checkout or game launch is needed. To check a different Adapt build, pass `-PauramAdaptJar=/absolute/path/to/AuramAdapt.jar`.

To test an unpublished pair, point Core's `interface_version` at this version. In Core run `./gradlew clean build smokeTestJar -x deployToModpack --no-daemon -PauramInterfaceDir=/absolute/path/to/AuramInterface/build/libs`. Then run this in Interface (Python 3.11+ and `javap` on PATH):

```sh
python3 tools/verify_split.py /path/to/auram-1.0.428-all.jar build/libs/AuramInterface-1.0.0.jar /path/to/AuramFlow-1.0.8.jar
```

For the initial migration add `--baseline /path/to/AuramCore-1.0.427.jar` to compare registrations, wire IDs, refmaps, resources and translations. These checks do not exercise the renderer, player input or a live server.

## Release

Advance `mod_version` in `gradle.properties`, land the tested source, then build the confirmed commit and publish the production jar under `v<version>` with `$deploy-to-modpack`. Compatible 1.x updates can ship independently. For an API change, publish Interface first, update Core's pin and verify its build against the published artifact without local overrides. Deliver breaking changes as a matched pair in one pack commit.
