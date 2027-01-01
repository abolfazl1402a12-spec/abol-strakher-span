package dev.abol.sssm;

import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.abol.sssm.core.Rules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Consumer;

final class SssmCommands {
    private static final String RESTART = " Leave and re-open the world (or restart the server) to apply.";

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sssm")
            .requires(s -> s.hasPermission(2))
            .then(Commands.literal("list").executes(c -> list(c.getSource(), ""))
                .then(Commands.argument("modid", StringArgumentType.word())
                    .executes(c -> list(c.getSource(), StringArgumentType.getString(c, "modid") + ":"))))
            .then(Commands.literal("mod")
                .then(Commands.argument("modid", StringArgumentType.word())
                    .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.05, 20))
                        .executes(c -> edit(c.getSource(), r -> r.mods.put(
                            StringArgumentType.getString(c, "modid"),
                            DoubleArgumentType.getDouble(c, "multiplier")))))))
            .then(Commands.literal("set")
                .then(Commands.argument("id", ResourceLocationArgument.id())
                    .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.05, 20))
                        .executes(c -> edit(c.getSource(), r -> r.structureSets.put(
                            ResourceLocationArgument.getId(c, "id").toString(),
                            DoubleArgumentType.getDouble(c, "multiplier")))))))
            .then(Commands.literal("global")
                .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.05, 20))
                    .executes(c -> edit(c.getSource(), r ->
                        r.globalMultiplier = DoubleArgumentType.getDouble(c, "multiplier")))))
            .then(Commands.literal("reset").executes(c -> edit(c.getSource(), r -> {
                r.globalMultiplier = 1.0;
                r.mods.clear();
                r.structureSets.clear();
            })))
            .then(Commands.literal("restore").executes(c -> restore(c.getSource())))
            .then(Commands.literal("report").executes(c -> export(c.getSource()))));
    }

    private static int list(CommandSourceStack source, String prefix) {
        int count = 0;
        for (var e : SpawnManager.report()) {
            if (!e.set().startsWith(prefix)) continue;
            String value = e.before() == null ? "unsupported placement"
                    : "spacing " + e.before().spacing() + " -> " + e.after().spacing()
                    + ", separation " + e.before().separation() + " -> " + e.after().separation();
            if (e.error() != null) value += " (error: " + e.error() + ")";
            String line = e.set() + ": " + value;
            source.sendSuccess(() -> Component.literal(line), false);
            count++;
        }
        int total = count;
        source.sendSuccess(() -> Component.literal(total + " structure sets"), false);
        return count;
    }

    private static int edit(CommandSourceStack source, Consumer<Rules> change) {
        try {
            Rules rules = RulesStore.load();
            change.accept(rules);
            RulesStore.save(rules);
            source.sendSuccess(() -> Component.literal("Saved." + RESTART), true);
            return 1;
        } catch (IOException e) {
            source.sendFailure(Component.literal("Not saved: " + e.getMessage()));
            return 0;
        }
    }

    private static int restore(CommandSourceStack source) {
        try {
            if (!RulesStore.restoreBackup()) {
                source.sendFailure(Component.literal("No backup yet."));
                return 0;
            }
            source.sendSuccess(() -> Component.literal("Previous rules restored." + RESTART), true);
            return 1;
        } catch (IOException e) {
            source.sendFailure(Component.literal("Restore failed: " + e.getMessage()));
            return 0;
        }
    }

    private static int export(CommandSourceStack source) {
        try {
            Files.createDirectories(RulesStore.dir());
            var path = RulesStore.dir().resolve("report.json");
            Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(SpawnManager.report()));
            source.sendSuccess(() -> Component.literal("Report written to config/sssm/report.json"), false);
            return 1;
        } catch (IOException e) {
            source.sendFailure(Component.literal("Report failed: " + e.getMessage()));
            return 0;
        }
    }
}
