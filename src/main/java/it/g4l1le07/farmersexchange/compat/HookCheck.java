package it.g4l1le07.farmersexchange.compat;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.bootstrap.HookStatus;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/** Says in the log, once, whether a hook into an installed mod is in place. */
public final class HookCheck {
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private HookCheck() {
    }

    /**
     * Looks at the hook when the server is about to start.
     *
     * @param target      class the hook goes into, by name: that mod's classes are never named here
     * @param working     what the log says when the hook is in place
     * @param consequence what the log says it means when it is not
     */
    public static void atServerStart(String modId, String target, String hook, String working, String consequence) {
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> {
            if (!REPORTED.add(hook)) {
                return;
            }
            HookStatus.State state = load(target, hook);
            if (state.usable()) {
                FarmersExchange.LOGGER.info(working);
            } else {
                String version = ModList.get().getModContainerById(modId)
                        .map(container -> container.getModInfo().getVersion().toString())
                        .orElse("?");
                FarmersExchange.LOGGER.error("Could not hook {} {} ({}: {}). {}", modId, version, target, state, consequence);
            }
        });
    }

    /** The state of a hook after loading its target: a mixin goes in only when the class loads. Not initialized. */
    public static HookStatus.State load(String target, String hook) {
        try {
            Class.forName(target, false, HookCheck.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            // The state says it: absent or unsupported.
        }
        return HookStatus.get(hook);
    }
}
