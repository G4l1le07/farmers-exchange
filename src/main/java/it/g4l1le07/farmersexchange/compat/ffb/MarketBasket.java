package it.g4l1le07.farmersexchange.compat.ffb;

import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The basket of the Farming for Blockheads market sells its whole stack or nothing. An offer of 16
 * pieces is always paid in full and the basket is refilled right after, so pieces left behind are
 * lost: a right click gave 8 of 16, a Shift+click with little room only what fitted.
 */
public final class MarketBasket {
    /** Slot of the market menu that holds what the selected offer sells. */
    public static final int BASKET_SLOT = 1;

    private MarketBasket() {
    }

    /** True for a Shift+click on the basket when the whole stack does not fit in the inventory. */
    public static boolean refusesQuickMove(MarketMenu menu, Player player, int index) {
        if (index != BASKET_SLOT) {
            return false;
        }
        ItemStack stack = menu.getSlot(BASKET_SLOT).getItem();
        return !stack.isEmpty() && !fits(menu, player, stack);
    }

    /**
     * Whether {@code moveItemStackTo} of the menu would move the whole stack: it fills the stacks
     * of the same item first, then puts the rest in one free slot.
     */
    private static boolean fits(MarketMenu menu, Player player, ItemStack stack) {
        int room = 0;
        int freeSlot = 0;
        for (Slot slot : menu.slots) {
            if (slot.container != player.getInventory()) {
                continue;
            }
            ItemStack there = slot.getItem();
            if (there.isEmpty()) {
                if (slot.mayPlace(stack)) {
                    freeSlot = Math.max(freeSlot, slot.getMaxStackSize(stack));
                }
            } else if (stack.isStackable() && ItemStack.isSameItemSameComponents(stack, there)) {
                room += Math.max(0, slot.getMaxStackSize(there) - there.getCount());
            }
        }
        return room + freeSlot >= stack.getCount();
    }
}
