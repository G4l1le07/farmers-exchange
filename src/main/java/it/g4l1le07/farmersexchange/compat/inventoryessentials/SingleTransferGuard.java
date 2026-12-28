package it.g4l1le07.farmersexchange.compat.inventoryessentials;

import it.g4l1le07.farmersexchange.bootstrap.HookStatus;
import it.g4l1le07.farmersexchange.compat.HookCheck;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Ctrl+click of Inventory Essentials moves one item. On the server it puts all but one aside,
 * leaves one in the slot, shift-clicks the slot and gives the rest back: to the slot, or to the
 * player when the slot still holds something. That only works with a slot that keeps what is
 * written into it. Checked on 21.1.20, {@code ServerInventoryTransfers.singleTransfer}:
 *
 * <ul>
 *   <li>the coins of the Bank Terminal of Numismatics are a view of the account: writing into the
 *       slot does nothing, 64 coins leave the account and 63 more are handed out;</li>
 *   <li>the basket of the Farming for Blockheads market keeps its one item when the inventory is
 *       full: nothing is paid and the other 15 are dropped at the player's feet.</li>
 * </ul>
 *
 * <p>So the transfer is refused from every slot that would not take its own item back: those two,
 * and the results of villagers, crafting tables and furnaces. The ignore lists of Inventory
 * Essentials are read by the client only; this check runs on the server, for any client.
 */
public final class SingleTransferGuard {
    public static final String MOD_ID = "inventoryessentials";
    private static final String TARGET = "net.blay09.mods.inventoryessentials.ServerInventoryTransfers";

    private SingleTransferGuard() {
    }

    public static void init() {
        HookCheck.atServerStart(MOD_ID, TARGET, HookStatus.SINGLE_TRANSFER,
                "Inventory Essentials found: Ctrl+click works only on slots that can take the item back",
                "Ctrl+click can create coins in the Bank Terminal and free goods in the market until Farmers' Exchange supports this version.");
    }

    /** True when the slot would not take its own item back. */
    public static boolean refuses(Slot slot) {
        ItemStack stack = slot.getItem();
        return !stack.isEmpty() && !slot.mayPlace(stack);
    }
}
