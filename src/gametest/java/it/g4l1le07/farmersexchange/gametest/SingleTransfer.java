package it.g4l1le07.farmersexchange.gametest;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** The Ctrl+click of Inventory Essentials as its packet runs it on the server, by reflection: the build does not have the mod. */
final class SingleTransfer {
    private SingleTransfer() {
    }

    static void run(ServerPlayer player, AbstractContainerMenu menu, Slot slot) {
        try {
            Class.forName("net.blay09.mods.inventoryessentials.ServerInventoryTransfers")
                    .getMethod("singleTransfer", ServerPlayer.class, AbstractContainerMenu.class, Slot.class)
                    .invoke(null, player, menu, slot);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
