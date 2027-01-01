import dev.abol.sssm.core.DensityMath;
import dev.abol.sssm.core.DensityMath.Grid;
import dev.abol.sssm.core.Rules;

public class CoreCheck {
    static void eq(Object a, Object b) { if (!a.equals(b)) throw new AssertionError(a + " != " + b); }
    static Grid run(int sp, int se, double m) { return DensityMath.apply(new Grid(sp, se), m, 8, 64, 1.5); }

    public static void main(String[] args) {
        eq(run(32, 8, 1), new Grid(32, 8));
        eq(run(32, 8, 4), new Grid(16, 4));
        eq(run(32, 8, 0.25), new Grid(64, 16));
        eq(run(10, 5, 20), new Grid(8, 4));      // floor at minSpacing
        eq(run(4, 2, 4), new Grid(4, 2));        // already tighter than the floor
        eq(run(80, 20, 4), new Grid(65, 16));    // rare protection caps at 1.5
        for (int sp = 1; sp <= 200; sp++)
            for (double m : new double[]{0.05, 0.5, 2, 20}) {
                Grid g = run(sp, sp - 1, m);
                if (g.separation() < 0 || g.separation() >= g.spacing()) throw new AssertionError(sp + " " + m);
            }
        Rules r = new Rules();
        r.mods.put("a", 2.0);
        r.structureSets.put("a:x", 3.0);
        eq(r.multiplierFor("a:x"), 3.0);
        eq(r.multiplierFor("a:y"), 2.0);
        eq(r.multiplierFor("b:y"), 1.0);
        System.out.println("CoreCheck: all checks passed");
    }
}
