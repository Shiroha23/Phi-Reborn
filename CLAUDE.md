# Phi Reborn

1.21.1 NeoForge port of GDavid's Phi (a Psi add-on). Mod id `phi`, package `io.github.shiroha23.phi`.

## Build and test
- Needs JDK 21: set `JAVA_HOME` to it (the machine's default `java` may be newer).
- Psi `1.21.1-110` from Modrinth Maven (BlameJared stops at 109). The GitHub master of Psi differs from that jar, so check APIs with `javap` on the jar in the Gradle cache.
- Dev NeoForge is `neo_version` in gradle.properties; the mod declares `[21.1.207,)`.
- Commands:
  - `./gradlew build` — jar in build/libs.
  - `./gradlew runGameTestServer` — must pass.
- GameTests and test structures live in `src/gametest`, never in `src/main`. The jar must contain no test code.

## Code conventions
- Psi pieces: `spell/ModPieces` (registry `PsiAPI.SPELL_PIECE_REGISTRY_TYPE_KEY`); groups are datapack JSON in `data/phi/psi/spell_piece_group`. CAD component stats: `data/phi/psi/cad_component`. Psi events: `PsiEvents.register`, not the NeoForge bus.
- Psi 110 has no add-on hooks for piece rendering or tooltips: `mixin/client/SpellPieceRendererMixin` dispatches to the renderers in `client/piece`. Keep client-only code in client classes (NeoForge no longer strips `@OnlyIn`).
- Data component values must be immutable (e.g. `ItemContainerContents`, not `ItemStack`).
- zh_cn uses Psi's terms: 启动式:/运算符:/选择符: (ASCII colon), 施术者, 术式, Psi能量, 矢量. No spaces between CJK and Latin text in lang files; Chinese docs (README.zh-CN.md, release notes) do put a space between them.

## Releases
- Bump `mod_version`, write `docs/release-notes/v<version>.md` (English, then Chinese), commit, push `main`, then push tag `v<version>`.
- `release.yml` checks tag == mod_version, builds, tests and publishes the jar. A version with `-` becomes a pre-release.
- CI skips commits that only touch docs (`**.md`, `docs/**`, `LICENSE*`).

## Working rules
- Ask before pushing, tagging or publishing, unless the user's current message says to.
- Don't state an unverified cause as fact.
- Compatibility issues with other mods: test with them temporarily, then commit only the fix and a neutral test. No build options or docs for other mods.
- Propose a new session for a new, independent task, instead of growing this one.
- Keep README.md and README.zh-CN.md in sync.

## Tests
- `./gradlew runGameTestServer`: GameTests in `src/gametest` (registry/data loading, piece results, items/blocks).
- `./gradlew runVisualTest`: client harness `client/VisualTestHarness`; writes `run/screenshots/phi_*.png` (6 expected) and logs `[visual test] done`.
