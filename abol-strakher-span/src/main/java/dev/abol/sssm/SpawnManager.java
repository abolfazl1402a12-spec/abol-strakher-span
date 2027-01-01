package dev.abol.sssm;

import dev.abol.sssm.core.DensityMath;
import dev.abol.sssm.core.DensityMath.Grid;
import dev.abol.sssm.core.Rules;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class SpawnManager {
    /** before/after are null when the placement type is not random spread (unsupported). */
    record Entry(String set, List<String> structures, String placement, Grid before, Grid after, String error) {}

    private static List<Entry> lastReport = List.of();

    static List<Entry> report() { return lastReport; }

    static void apply(MinecraftServer server, Rules rules) {
        List<Entry> entries = new ArrayList<>();
        for (var e : server.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).entrySet()) {
            String id = e.getKey().location().toString();
            StructureSet set = e.getValue();
            List<String> structures = set.structures().stream()
                    .map(s -> s.structure().unwrapKey().map(k -> k.location().toString()).orElse("?"))
                    .toList();
            String type = set.placement().getClass().getName();
            Grid before = null, after = null;
            String error = null;
            if (set.placement() instanceof RandomSpreadStructurePlacement p) {
                before = PlacementAccess.read(p);
                after = before;
                try {
                    Grid wanted = DensityMath.apply(before, rules.multiplierFor(id),
                            rules.minSpacing, rules.rareSpacing, rules.rareMaxMultiplier);
                    if (!wanted.equals(before)) {
                        PlacementAccess.write(p, wanted);
                        after = wanted;
                    }
                } catch (ReflectiveOperationException | RuntimeException ex) {
                    error = ex.getMessage();
                    SssmMod.LOG.error("Could not change {}", id, ex);
                    try {
                        PlacementAccess.write(p, before);
                    } catch (ReflectiveOperationException | RuntimeException rollback) {
                        SssmMod.LOG.error("Rollback failed for {}", id, rollback);
                    }
                }
            }
            entries.add(new Entry(id, structures, type, before, after, error));
        }
        entries.sort(Comparator.comparing(Entry::set));
        lastReport = List.copyOf(entries);
    }
}
