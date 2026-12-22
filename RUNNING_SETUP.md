# MTN-layer-1.7.10 build & packaging (RUNNING_SETUP)

This repo assembles the heavy 1.7.10 heritage-layer jar that the Fabric host mod
resolves and boots (mtn-layer / fabric library mod id). It is a pure packaging
repo: `./gradlew assembleLayer` produces `build/libs/mtn-layer-1.7.10.jar`.

## What the jar contains

* `mtn/minecraft_layer/**` + `mtn/forge_layer/**` — relocated vanilla 1.7.10 +
  Forge/FML + launchwrapper, merged first-wins from the committed vendored jars
  (`vendored/forge-phantom-1.7.10.jar`, `vendored/launchwrapper-1.12-phantom.jar`,
  `vendored/Start.class`). These vendored inputs are IRREPLACEABLE (the original
  relocation tooling is gone with the research sandboxes) and stay committed.
* `mtn_payload/1.7.10/{assets,root}/**` — the relocated jar's own small 1.7.10
  assets, hidden from the Fabric 1.21.1 resource manager.
* `mtn_payload/1.7.10/libs/*.jar` — the 31 standalone 1.7.10 runtime libraries,
  flattened (verified unique basenames).
* `mtn_payload/1.7.10/natives/` — 64-bit ONLY natives: `liblwjgl64.so`,
  `libopenal64.so`, `libjinput-linux64.so`. The 32-bit variants are never staged
  (the build task asserts this). At extraction the host adds the unsuffixed
  aliases LWJGL 2.9.1 asks the OS loader for — `liblwjgl.so -> liblwjgl64.so`,
  `libopenal.so -> libopenal64.so`, `libjinput-linux.so -> libjinput-linux64.so`
  — as symlinks (copy fallback); idempotent and re-applied on every extraction
  (MTN-PAYLOAD-NATIVES-ALIAS).
* `mtn_payload/1.7.10/minecraft-1.7.10.jar` — the vanilla 1.7.10 jar.
* `mtn_payload/1.7.10/mcp-conf/{fields,methods}.csv` — mcp name maps.
* `mtn_payload/1.7.10/assets/**` — the FULL distributed 1.7.10 assets from the stand
  (`mcp/jars/assets`; ~107 MiB staged: 957 textures, 532 sounds, lang + indexes + realms;
  MTN-COMPAT-001). The relocated jar's own small assets collide with this set under the same
  `mtn_payload/1.7.10/assets/` keys and win (first-wins); the full textures/sounds are added.
* `fabric.mod.json` at the jar root (valid Fabric 1.21.1 library mod; no
  entrypoints; the payload is never under class packages).

## The runtime payload must come from the read-only stand (build time only)

`assembleLayer` stages the payload above from the sibling read-only stand
`../MTN-1.7.10-mcp` (build input only; the running game never reads it):

    ../MTN-1.7.10-mcp/mcp/jars/libraries              -> libs/*.jar (flattened)
    ../MTN-1.7.10-mcp/mcp/jars/versions/1.7.10/1.7.10-natives -> natives/ (64-bit only)
    ../MTN-1.7.10-mcp/mcp/jars/versions/1.7.10/1.7.10.jar    -> minecraft-1.7.10.jar
    ../MTN-1.7.10-mcp/mcp/conf/{fields,methods}.csv     -> mcp-conf/
    ../MTN-1.7.10-mcp/mcp/jars/assets                    -> assets/ (full 1.7.10 assets)

The stand must exist at that sibling path when assembling. The host extracts
`mtn_payload/1.7.10/**` from the jar on first run into
`<Fabric configDir>/mtn/1.7.10` (idempotent) and uses it for libs / natives /
vanilla jar / mcp csvs / assets with no flags. The 1.7.10 resource manager serves
the textures/sounds through the loader's getResource fallback, so the 1.7.10 client
window renders the title panorama and in-world block textures from the jar.

## Build

    ./gradlew assembleLayer          # -> build/libs/mtn-layer-1.7.10.jar (~128 MiB)

No runtime flags, no Java toolchain beyond JDK 21, no modification of the stand.
