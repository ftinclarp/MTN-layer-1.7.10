# AGENT_STATE — MTN layer v1

Goal: Fabric 1.21.1 compatibility layer for Forge 1.7.10 mods.
NeoForge is a non-goal for v1.

Versioning:
- mc_version = 1.7.10
- forge_version = 10.13.4.1614 (canonical; older 1.7.10 builds are subsets)
- layer version = 1.7.10-0.1.0
- contract file = schema/api-contract-1.7.10.json (must contain mc_version)
- coverage report = coverage-1.7.10.json

Approach: contract-first reimplementation.
- Oracle lives OUTSIDE this project:
  ~/mtn-archive/2026-12-16/MTN-layer-1.7.10/
  (mc_src = vanilla 1.7.10 MCP; forge_src = decompiled Forge 1.7.10, once prepared)
- Contract is frozen and versioned.
- Layer is written from scratch against the contract.
- T0 tests are generated from the contract; T1/T2 are hand-written.
- Coverage is deterministic: coverage-1.7.10.json with mc_version, forge_version,
  contract_hash, layer_version, test_source_hash, corpus_hash.

Packages:
- net.minecraft.* -> mtn.minecraft_layer.net.minecraft.*
- cpw.mods.fml.* / net.minecraftforge.* -> mtn.forge_layer.cpw.mods.fml.* /
  mtn.forge_layer.net.minecraftforge.*
- Import rewriting belongs to MTN-transformer-1.7.10, not to TransformStage
  and not to the layer.

v0 subset: MathHelper, NBTBase, NBTTagCompound, NBTTagList, Block, Item,
ItemStack, World, TileEntity, Vec3.

Rules for the agent:
- Do not audit the whole repo. Do not refactor. Do not commit.
- One task = one file or one function. Read only what the task names.
- If blocked, output BLOCKED: <reason> and stop.
- Output format is set per task (diff / JSON / list).

## Test-author mode (2026-12-18)

Only tests + schema. src/main is frozen and owned by a later implementer.
Consequence: ALL T1 tests are reflection-based
  (Class.forName / getMethod / getField / invoke).
No compile-time references to implementation types — otherwise the whole
test source-set fails to compile and previously-green tests regress.
Red tests are expected and correct (ClassNotFoundException, NoSuchMethod).

## TDD rule

commit adds schema + T0 + T1 FIRST, impl AFTER (by someone else).
If a T1 assertion passes against an unimplemented class — assertion wrong.
Oracle toString of fresh tags: "0b", "\"\"", "[0 bytes]", "{}", not type name.

## Oracle (do not re-decompile)

vanilla: ~/mtn-archive/2026-12-16/MTN-layer-1.7.10/mc_src/minecraft/net/minecraft/
forge:   ~/mtn-archive/2026-12-16/forge_mcp_src/
javap:   ~/mtn-archive/2026-12-16/oracle-javap-v1.txt

## Coverage (reviewer corrections applied 2026-12-18)

- Coverage is 21/22 symbols T0+T1: NBTBase$NBTPrimitive is T0-only (abstract
  nested class, no independent behavior to test).
- World T1 is now B-tests, not S-only: since World is abstract it is not
  instantiated; behavior is exercised through the pure static
  World.doesBlockHaveSolidTopSurface(IBlockAccess,x,y,z) fed by a
  java.lang.reflect.Proxy IBlockAccess backed by a reflected Block(Material):
    * new Block(Material.rock) -> true   (Material.isOpaque()==true &&
      Block.renderAsNormalBlock()==true, oracle World.java:2724-2729)
    * new Block(Material.air)  -> false  (MaterialTransparent.blocksMovement()
      ==false -> isOpaque()==false)
  Both assertions are oracle-derived (no guessed values).

- GameRegistry find*/makeItemStack & OreDictionary doesOreNameExist/getOres/
  getOreNames T1 added (oracle-cited). NOTE: OreDictionary.getOreNames()
  cannot assert "empty on fresh state" — its OWN static init runs
  initVanillaEntries() (OreDictionary.java:55-56), so the dictionaries are
  populated at class load. Tests instead assert oracle invariants that hold
  whatever the registries contain (unknown-name probes + idToName/nameToId
  sync). GameData delegation: findBlock/findItem/findItemStack/unknown-item
  makeItemStack return null per oracle; they require GameData at impl time
  (GameRegistry cannot compile without it).

- Contract hash provenance (2026-12-18): contract_hash is now defined and
  reproduced by tools/contract_hash.py. Spec: sha256 of the schema JSON with
  the contract_hash member removed, serialized jq -S -c equivalent (sorted
  keys, no whitespace, UTF-8, trailing newline). Reproduce:
      python3 tools/contract_hash.py schema/api-contract-1.7.10.json
  Verified byte-identical to `jq -S -c 'del(.contract_hash)' <file> | sha256sum`.
  contract_revision was bumped 20 -> 21 for this provenance fix; the symbols
  array is unchanged (22 symbols, byte-identical prior entries).

- MathHelperBehaviorTest made reflection-only (2026-12-18): removed the
  pre-existing direct `import mtn...MathHelper`; all 34 calls now go through
  Class.forName/getMethod/invoke. Converted denormalizeClamp assertions to the
  oracle (DDD)D signature. Still green 34/34 (MathHelper is implemented).
