package dev.abol.sssm.core;

import java.util.Map;
import java.util.TreeMap;

/** Serialized to config/sssm/rules.json. A structure set rule wins over a mod rule. */
public final class Rules {
    public double globalMultiplier = 1.0;
    public int minSpacing = 8;
    public int rareSpacing = 64;
    public double rareMaxMultiplier = 1.5;
    public Map<String, Double> mods = new TreeMap<>();
    public Map<String, Double> structureSets = new TreeMap<>();

    public double multiplierFor(String setId) {
        Double bySet = structureSets.get(setId);
        if (bySet != null) return bySet;
        String namespace = setId.substring(0, Math.max(0, setId.indexOf(':')));
        return mods.getOrDefault(namespace, globalMultiplier);
    }
}
