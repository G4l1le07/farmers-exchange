package it.g4l1le07.farmersexchange.mixin.ffb;

import net.blay09.mods.farmingforblockheads.menu.MarketBasketSlot;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The basket of the Farming for Blockheads market gives its whole stack however it is taken (right
 * click, drop key), like the results of villagers: the price is always that of the whole stack.
 *
 * <p>Adds an override of {@code Slot.remove}. The mixin plugin leaves it out if the basket slot
 * gets one of its own.
 */
@Mixin(value = MarketBasketSlot.class, remap = false)
public abstract class MarketBasketSlotMixin extends Slot {
    private MarketBasketSlotMixin(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public ItemStack remove(int amount) {
        return super.remove(amount <= 0 ? amount : getItem().getCount());
    }
}
