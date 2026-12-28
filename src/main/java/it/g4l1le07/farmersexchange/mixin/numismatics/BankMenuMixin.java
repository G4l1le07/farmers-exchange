package it.g4l1le07.farmersexchange.mixin.numismatics;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Shift+click on a coin of the Bank Terminal of Numismatics moves up to 64 coins to the inventory
 * and then takes that many from the account, even when only some of them found room: the others
 * were lost. Here only the coins that reached the inventory leave the account.
 *
 * <p>{@code moved} is the stack the menu tried to move: what is left in it did not find room. Empty
 * means that everything went in, and the call stays as it is (also for the card slot, which holds
 * one card).
 *
 * <p>Applied only when Numismatics is installed and the method still has exactly one such call, see
 * FarmersExchangeMixinPlugin.
 */
@Pseudo
@Mixin(targets = "dev.ithundxr.createnumismatics.content.bank.BankMenu", remap = false)
public abstract class BankMenuMixin {
    @WrapOperation(
            method = "quickMoveStack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;remove(I)Lnet/minecraft/world/item/ItemStack;"),
            require = 0)
    private ItemStack farmersexchange$takeOnlyWhatMoved(Slot slot, int count, Operation<ItemStack> original,
                                                        @Local(ordinal = 0) ItemStack moved) {
        return original.call(slot, count - moved.getCount());
    }
}
