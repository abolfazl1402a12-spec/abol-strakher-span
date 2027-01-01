package dev.abol.sssm.core;

/** Random-spread placement puts one attempt per spacing x spacing chunk cell, so density ~ 1 / spacing^2. */
public final class DensityMath {
    public static final int MAX_SPACING = 4096;

    public record Grid(int spacing, int separation) {}

    public static Grid apply(Grid original, double multiplier, int minSpacing,
                             int rareSpacing, double rareMaxMultiplier) {
        if (!(multiplier > 0) || Double.isInfinite(multiplier)) {
            throw new IllegalArgumentException("multiplier must be a positive number");
        }
        double m = multiplier;
        if (original.spacing() >= rareSpacing) m = Math.min(m, rareMaxMultiplier);
        if (m == 1.0) return original;

        int spacing = (int) Math.round(original.spacing() / Math.sqrt(m));
        // Boosting never pushes below minSpacing, and never widens a grid that was already tighter.
        if (m > 1) spacing = Math.max(spacing, Math.min(minSpacing, original.spacing()));
        spacing = Math.max(1, Math.min(MAX_SPACING, spacing));

        int separation = (int) Math.round(original.separation() * (double) spacing / original.spacing());
        separation = Math.max(0, Math.min(spacing - 1, separation));
        return new Grid(spacing, separation);
    }

    private DensityMath() {}
}
