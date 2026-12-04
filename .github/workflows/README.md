# Echo TierTagger (source)

Client-side mod that shows Echo Tiers ranks next to player names: `HT1 | Name` above the head and `HT1 Name` in the tab list.

## Status: not compiled yet
This source was written without network access, so it has **not been built or run**. Expect to fix small
version-specific compile errors on the first build (Minecraft renames things between versions). Test in game before you publish.

## Targets
| Loader | Minecraft | Jar |
|---|---|---|
| Fabric | 1.21.11 | echotiers-fabric-mc1.21.11-1.0.0.jar (Java 21) |
| Fabric | 26.1, 26.1.x, 26.2, 26.3 | echotiers-fabric-mc26.1-26.3-1.0.0.jar (Java 25) |
| NeoForge | 1.21.11 | echotiers-neoforge-mc1.21.11-1.0.0.jar (21.11.48+) |
| NeoForge | 26.1.2 / 26.2 / 26.3 | one jar each (see `versions.properties`) |

Fabric API is **not** required, only Fabric Loader 0.19+. Update the NeoForge versions in `versions.properties` if newer builds exist.

## Build on GitHub (no setup on your PC)
1. Create a new GitHub repo and upload everything in this folder (keep the hidden `.github` folder; GitHub Desktop or `git push` handles it best).
2. Open the **Actions** tab. Every push to `main` builds all 6 jars. Click a run to download them under *Artifacts*.
3. To publish: tag a release, e.g. `git tag v1.0.0 && git push --tags`. The workflow builds everything and attaches the jars to a GitHub Release.
4. In `Echo_Tiers.html` set `const GH='yourname/yourrepo';` so the Download buttons point at that release (tag `v1.0.0` must match `DL.ver`).

If a job goes red, open it and read the compile error; fix and push again. Each job is one jar, so one broken version does not block the others.

## Build locally
1. Install Gradle 9.6+ (or run `gradle wrapper --gradle-version 9.6.0` once to create `gradlew`).
2. `./build-all.sh` (Windows: `build-all.bat`). Jars land in `dist/`.
3. Single target example: `gradle :neoforge:build -Ploader=neoforge -Pmc=26.3`

## Where the tiers come from
- `common/src/main/resources/echotiers_tiers.json` is a snapshot of the website's demo data (12 players).
- Set `apiUrl` in `config/echotiers.json` to a URL serving the same JSON to get live data:
```json
{ "players": { "Vexorin": { "crystal": "HT1", "sword": "LT2" } } }
```
Valid tiers: HT1-HT5, LT1-LT5. Modes: crystal, uhc, pot, nethop, diasmp, sword, axe, mace, spear, cart.

## Config (`config/echotiers.json`)
`apiUrl`, `gamemode` ("best" or one mode), `showAboveHead`, `showInTabList`, `refreshMinutes`.

## How it works
Two mixins, both optional (`require = 0`, so a renamed method disables that feature instead of crashing):
- `Player#getDisplayName` -> name tag above heads
- `PlayerTabOverlay#getNameForDisplay` -> tab list
