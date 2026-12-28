package it.g4l1le07.farmersexchange.gametest;

import com.mojang.authlib.GameProfile;
import it.g4l1le07.farmersexchange.FarmersExchange;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

/**
 * Real server players with a connection that sends nothing. They are not on the player list: other
 * mods send packets to everybody on it, and a player without a client cannot take them.
 */
final class TestPlayers {
    private TestPlayers() {
    }

    /** A survival player standing in the test. Whoever asks also calls {@link #remove}. */
    static ServerPlayer join(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "test-player");
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile, ClientInformation.createDefault());
        player.connection = new Mute(level.getServer(), player, CommonListenerCookie.createInitial(profile, false));
        player.setGameMode(GameType.SURVIVAL);
        BlockPos feet = helper.absolutePos(new BlockPos(1, 2, 1));
        player.moveTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
        return player;
    }

    /** Logs the player out the way the server does: event, save, then the open menu is closed. */
    static void logOut(ServerPlayer player) {
        player.server.getPlayerList().remove(player);
    }

    /** Runs something with the player on the server's list, within one tick: nobody else gets to send it packets. */
    @SuppressWarnings("unchecked")
    static void whileListed(ServerPlayer player, Runnable action) {
        List<ServerPlayer> players;
        try {
            Field field = PlayerList.class.getDeclaredField("players");
            field.setAccessible(true);
            players = (List<ServerPlayer>) field.get(player.server.getPlayerList());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        players.add(player);
        try {
            action.run();
        } finally {
            players.remove(player);
        }
    }

    /** How many of an item are in the inventory saved on disk for the player. */
    static int saved(ServerPlayer player, String item) {
        Path file = player.server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(player.getStringUUID() + ".dat");
        try {
            CompoundTag data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            int count = 0;
            for (Tag entry : data.getList("Inventory", Tag.TAG_COMPOUND)) {
                CompoundTag stack = (CompoundTag) entry;
                count += stack.getString("id").equals(item) ? stack.getInt("count") : 0;
            }
            return count;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Takes away what the player left on the ground. */
    static void remove(ServerPlayer player) {
        player.containerMenu = player.inventoryMenu;
        onTheGround(player).forEach(ItemEntity::discard);
    }

    /** The packets of this mod sent to the player so far. */
    static <T extends CustomPacketPayload> List<T> received(ServerPlayer player, Class<T> type) {
        return ((Mute) player.connection).payloads.stream().filter(type::isInstance).map(type::cast).toList();
    }

    private static final class Mute extends ServerGamePacketListenerImpl {
        private final List<CustomPacketPayload> payloads = new ArrayList<>();

        Mute(MinecraftServer server, ServerPlayer player, CommonListenerCookie cookie) {
            super(server, new Connection(PacketFlow.SERVERBOUND), player, cookie);
        }

        @Override
        public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
            if (packet instanceof ClientboundCustomPayloadPacket custom) {
                payloads.add(custom.payload());
            }
        }

        /** As a client with this mod, and no other, would say. */
        @Override
        public boolean hasChannel(ResourceLocation channel) {
            return channel.getNamespace().equals(FarmersExchange.MOD_ID);
        }
    }

    /** Fills every free slot of the inventory (not armor and offhand) with something that stacks with nothing. */
    static void fill(ServerPlayer player, Item unstackable) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size(); i++) {
            if (inventory.items.get(i).isEmpty()) {
                inventory.items.set(i, new ItemStack(unstackable));
            }
        }
    }

    static List<ItemEntity> onTheGround(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(6));
    }

    static int onTheGround(ServerPlayer player, Item item) {
        return onTheGround(player).stream().map(ItemEntity::getItem).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }
}
