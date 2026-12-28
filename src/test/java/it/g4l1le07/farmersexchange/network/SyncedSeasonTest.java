package it.g4l1le07.farmersexchange.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import it.g4l1le07.farmersexchange.api.FarmSubSeason;
import org.junit.jupiter.api.Test;

class SyncedSeasonTest {
    @Test
    void theSeasonIsForgottenOnLeavingTheServer() {
        assertNull(SyncedSeason.get());
        SyncedSeason.accept(FarmSubSeason.EARLY_SUMMER);
        SyncedSeason.accept(FarmSubSeason.MID_SUMMER);
        assertEquals(FarmSubSeason.MID_SUMMER, SyncedSeason.get());
        SyncedSeason.clear();
        assertNull(SyncedSeason.get());
    }
}
