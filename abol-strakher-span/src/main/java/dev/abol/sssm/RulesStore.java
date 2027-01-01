package dev.abol.sssm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.abol.sssm.core.Rules;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class RulesStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    static Path dir() { return FMLPaths.CONFIGDIR.get().resolve("sssm"); }
    private static Path file() { return dir().resolve("rules.json"); }
    private static Path backup() { return dir().resolve("rules.json.bak"); }

    static synchronized Rules load() throws IOException {
        if (!Files.exists(file())) return new Rules();
        try {
            Rules rules = GSON.fromJson(Files.readString(file()), Rules.class);
            if (rules == null || rules.mods == null || rules.structureSets == null) {
                throw new IOException("rules.json is incomplete");
            }
            return rules;
        } catch (com.google.gson.JsonParseException e) {
            throw new IOException("rules.json is not valid JSON", e);
        }
    }

    static synchronized void save(Rules rules) throws IOException {
        Files.createDirectories(dir());
        if (Files.exists(file())) Files.copy(file(), backup(), StandardCopyOption.REPLACE_EXISTING);
        Path tmp = dir().resolve("rules.json.tmp");
        Files.writeString(tmp, GSON.toJson(rules));
        Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
    }

    static synchronized boolean restoreBackup() throws IOException {
        if (!Files.exists(backup())) return false;
        Files.copy(backup(), file(), StandardCopyOption.REPLACE_EXISTING);
        return true;
    }
}
