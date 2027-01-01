# Graph Report - g  (2027-01-01)

## Corpus Check
- 11 files · ~1,618 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 3 file(s) not represented in the graph (top: .properties 1, .toml 1, .mcmeta 1)

## Summary
- 80 nodes · 140 edges · 10 communities (2 shown, 8 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 2 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3f7a94be`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Rules
- SpawnManager.java
- SssmMod.java
- .write
- RulesStore
- .register
- Smart Structure Spawn Manager (SSSM) — Forge 1.20.1

## God Nodes (most connected - your core abstractions)
1. `Rules` - 11 edges
2. `Grid` - 10 edges
3. `RulesStore` - 8 edges
4. `SssmCommands` - 6 edges
5. `DensityMath` - 6 edges
6. `PlacementAccess` - 5 edges
7. `SpawnManager` - 4 edges
8. `Entry` - 4 edges
9. `SssmMod` - 4 edges
10. `CoreCheck` - 4 edges

## Surprising Connections (you probably didn't know these)
- `Entry` --references--> `Grid`  [EXTRACTED]
  abol-strakher-span/src/main/java/dev/abol/sssm/SpawnManager.java → abol-strakher-span/src/main/java/dev/abol/sssm/core/DensityMath.java

## Import Cycles
- None detected.

## Communities (10 total, 8 thin omitted)

### Community 0 - "Rules"
Cohesion: 0.24
Nodes (4): DensityMath, Grid, Rules, CoreCheck

### Community 7 - "Smart Structure Spawn Manager (SSSM) — Forge 1.20.1"
Cohesion: 0.40
Nodes (4): Graph, Not implemented yet, Smart Structure Spawn Manager (SSSM) — Forge 1.20.1, Works in this stage (pending first build)

## Knowledge Gaps
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Rules` connect `Rules` to `SssmCommands.java`, `SpawnManager.java`, `RulesStore`, `.register`?**
  _High betweenness centrality (0.371) - this node is a cross-community bridge._
- **Should `SssmCommands.java` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `Grid` connect `Rules` to `SpawnManager.java`, `.write`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._