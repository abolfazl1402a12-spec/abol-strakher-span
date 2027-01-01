package dev.abol.sssm;

import dev.abol.sssm.core.DensityMath.Grid;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Writes spacing/separation of a loaded placement. Fields are found by probing the getters,
 * so no obfuscated (SRG) names are needed.
 */
final class PlacementAccess {
    private static Field spacingField;
    private static Field separationField;

    static Grid read(RandomSpreadStructurePlacement p) {
        return new Grid(p.spacing(), p.separation());
    }

    static void write(RandomSpreadStructurePlacement p, Grid grid) throws ReflectiveOperationException {
        resolve(p);
        spacingField.setInt(p, grid.spacing());
        separationField.setInt(p, grid.separation());
        if (!read(p).equals(grid)) throw new ReflectiveOperationException("placement ignored the new values");
    }

    private static synchronized void resolve(RandomSpreadStructurePlacement p) throws ReflectiveOperationException {
        if (spacingField != null && separationField != null) return;
        Field spacing = null, separation = null;
        for (Field f : RandomSpreadStructurePlacement.class.getDeclaredFields()) {
            if (f.getType() != int.class || Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            int old = f.getInt(p);
            int sentinel = Integer.MIN_VALUE + 7;
            f.setInt(p, sentinel);
            if (p.spacing() == sentinel) spacing = f;
            if (p.separation() == sentinel) separation = f;
            f.setInt(p, old);
        }
        if (spacing == null || separation == null) {
            throw new ReflectiveOperationException("spacing/separation fields not found");
        }
        spacingField = spacing;
        separationField = separation;
    }
}
