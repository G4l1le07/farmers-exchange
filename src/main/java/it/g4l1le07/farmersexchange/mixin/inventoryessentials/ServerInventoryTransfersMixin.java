package it.g4l1le07.farmersexchange.mixin.inventoryessentials;

import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stops the single item transfer of Inventory Essentials (Ctrl+click) on slots that would not take
 * the item back, see {@link SingleTransferGuard}. Applied only when Inventory Essentials is
 * installed and the method is still there, see FarmersExchangeMixinPlugin.
 */
@Pseudo
@Mixin(targets = "net.blay09.mods.inventoryessentials.ServerInventoryTransfers", remap = false)
public abstract class ServerInventoryTransfersMixin {
    @Inject(method = "singleTransfer", at = @At("HEAD"), cancellable = true, require = 0)
    private static void farmersexchange$onlyWhereTheItemFitsBack(ServerPlayer player, AbstractContainerMenu menu, Slot slot,
                                                                 CallbackInfo callback) {
        if (SingleTransferGuard.refuses(slot)) {
            callback.cancel();
        }
    }
}
