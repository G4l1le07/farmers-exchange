package it.g4l1le07.farmersexchange.network;

import it.g4l1le07.farmersexchange.api.FarmSubSeason;
import org.jetbrains.annotations.Nullable;

/**
 * The sub-season of the server's Overworld, as the server last said. No game types here, so the
 * class is harmless on a dedicated server (where it stays empty).
 */
public final class SyncedSeason {
    /** Null until the server says something: a server without the mod, or with an older one, never does. */
    @Nullable
    private static volatile FarmSubSeason subSeason;

    private SyncedSeason() {
    }

    /** Applies a packet from the server. */
    public static void accept(FarmSubSeason current) {
        subSeason = current;
    }

    @Nullable
    public static FarmSubSeason get() {
        return subSeason;
    }

    /** Forgets the season, when leaving a server. */
    public static void clear() {
        subSeason = null;
    }
}
