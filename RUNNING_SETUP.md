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

### JDK support (MTN-COMPAT-002-B)

The Fabric host boots the 1.7.10 side headless by default (`-Dphantom.showWindow` defaults to
`false`; MTN-COMPAT-002-C), so no LWJGL2 / JAWt / window is ever created and any JDK 21 works. The
only paths that load LWJGL2 are the explicit real 1.7.10 window and the world-driven runs. There,
the bundled Microsoft JDK fails in LWJGL2 `Sys.<clinit>` with `libjawt.so: version
'SUNWprivate_1.1' not found`; use a system OpenJDK 21 (e.g. `/usr/lib/jvm/java-21-openjdk`). The
host detects that failure and logs an actionable "switch instance Java to a system OpenJDK 21"
message instead of the silent "capture not ready within 60s".

### Auto-bridge (MTN-COMPAT-002-A)

The 1.7.10 payload is a pure runtime guest: the host scans `Block.blockRegistry` /
`Item.itemRegistry` after FML LoadComplete, filters the vanilla `minecraft:`/`mcp:` entries, and
registers one 1.21.1 proxy per non-vanilla entry name-spaced by the entry's 1.7.10 modid
(`ironchest:blockironchest`, `ironchest:irongoldupgrade`, `mtnexample:myblock`, ...). Metadata
sub-variants are NOT expanded (one proxy per registry entry) and textures/models are placeholder
defaults. Nothing in the layer jar's packaging affects this; it is documented here because the
payload's registry shape decides what proxies appear.

### Proxy-bridge test matrix (MTN-TESTGAP-001)

The bridge is covered by a two-mode matrix that turns the old "can't create intrusive holders"
regression into hard smoke failures instead of swallowed WARNs:

* **A — runtimeOnly selftest** (fabric-api present, `-Dphantom.selftest=true
  -Dphantom.runtimeOnly=true`): headless FML lifecycle + capture + registration, 28 checks.
* **B — default-client smoke** (`-Dphantom.smoke=true`, no runtimeOnly): the normal auto-launch
  boot. Asserts zero swallowed proxy failures, `registered == captured` (13 == 13), every captured
  id present in the 1.21.1 registries (blocks + their BlockItems, items), and — mode-aware — either
  registration-before-freeze (fabric-api present, the standard) or the loud defrost fallback
  (fabric-api absent, degradation).

fabric-api IS the standard runtime dependency and is REQUIRED for full function (creative tabs via
`ItemGroupEvents`, tags/recipes interop, registry-sync freezing past mod init). Without fabric-api
the client still boots and the bridge still registers (degraded): frozen registries are defrosted
locally around the bridge registrations (loud warning, no creative-tab population, registry
consistency verified after refreeze).

Launcher-parity smoke (real KnotClient, dist mods, no Loom dev, no `-Dphantom.*` flags):

    FABRIC_API=1 scripts/launcher-parity-smoke.sh   # primary cell: 13/13 registered, 0 failures
    FABRIC_API=0 scripts/launcher-parity-smoke.sh   # degradation cell: no crash, loud fallback warning

Regression proof (the default-client smoke catches the bug it was added for):

    ./gradlew runClient -PnoFabricApi -Dphantom.smoke=true                          # GREEN (fix)
    ./gradlew runClient -PnoFabricApi -Dphantom.smoke=true -Dphantom.noDefrostFallback=true  # RED (old behavior)

The RED run replays the exact pre-fix state (captured 13 / registered 0 / 13 swallowed failures) and
the smoke fails hard; re-running without `-Dphantom.noDefrostFallback` returns it to GREEN.
