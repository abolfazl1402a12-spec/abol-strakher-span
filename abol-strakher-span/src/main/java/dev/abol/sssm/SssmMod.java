package dev.abol.sssm;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Mod(SssmMod.ID)
public final class SssmMod {
    public static final String ID = "sssm";
    static final Logger LOG = LoggerFactory.getLogger(ID);

    public SssmMod() {
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> SssmCommands.register(e.getDispatcher()));
        // Registries are loaded but levels are not yet created, so generators see the new values.
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent e) -> {
            try {
                SpawnManager.apply(e.getServer(), RulesStore.load());
            } catch (IOException ex) {
                LOG.error("Rules not loaded; structure placement left unchanged", ex);
            }
        });
    }
}
