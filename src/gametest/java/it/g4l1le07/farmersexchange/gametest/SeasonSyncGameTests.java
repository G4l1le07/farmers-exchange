package it.g4l1le07.farmersexchange.gametest;

import io.netty.buffer.Unpooled;
import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.api.FarmSubSeason;
import it.g4l1le07.farmersexchange.network.SeasonSyncPayload;
import it.g4l1le07.farmersexchange.season.SeasonTracker;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The season of the Overworld sent to clients, for the prices shown in the other dimensions. */
@GameTestHolder(FarmersExchange.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SeasonSyncGameTests {
    private SeasonSyncGameTests() {
    }

    @GameTest(template = "empty", batch = "season_sync_login")
    public static void theSeasonIsSentAtLogin(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            SeasonTracker.get().onPlayerLoggedIn(new PlayerEvent.PlayerLoggedInEvent(player));
            FarmSubSeason now = SeasonTracker.get().read(helper.getLevel().getServer().overworld()).subSeason();
            helper.assertTrue(TestPlayers.received(player, SeasonSyncPayload.class).equals(List.of(new SeasonSyncPayload(now))),
                    "in " + now + " the player got " + TestPlayers.received(player, SeasonSyncPayload.class));
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "season_sync_codec")
    public static void everySubSeasonGoesThroughThePacket(GameTestHelper helper) {
        for (FarmSubSeason subSeason : FarmSubSeason.values()) {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            SeasonSyncPayload.STREAM_CODEC.encode(buffer, new SeasonSyncPayload(subSeason));
            helper.assertTrue(SeasonSyncPayload.STREAM_CODEC.decode(buffer).subSeason() == subSeason && !buffer.isReadable(), "lost: " + subSeason);
        }
        helper.succeed();
    }
}
