package it.g4l1le07.farmersexchange.mixin.ffb;

import it.g4l1le07.farmersexchange.compat.ffb.MarketBasket;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A Shift+click on the basket of the Farming for Blockheads market buys only when the whole stack
 * fits in the inventory, see {@link MarketBasket}.
 */
@Mixin(value = MarketMenu.class, remap = false)
public abstract class MarketMenuQuickMoveMixin {
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, require = 0)
    private void farmersexchange$wholeStackOrNothing(Player player, int index, CallbackInfoReturnable<ItemStack> callback) {
        if (MarketBasket.refusesQuickMove((MarketMenu) (Object) this, player, index)) {
            callback.setReturnValue(ItemStack.EMPTY);
        }
    }
}
