package it.g4l1le07.farmersexchange.mixin.sellingbin;

import com.wdiscute.sellingbin.bin.SellingBinBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A right click with a product on the Selling Bin adds it to the stack inside without telling the
 * game that the bin changed: if nothing else changed in the chunk, the added pieces were not
 * saved. Here the bin is marked as changed after every such click.
 */
@Mixin(value = SellingBinBlock.class, remap = false)
public abstract class SellingBinBlockMixin {
    @Inject(method = "useItemOn", at = @At("RETURN"), require = 0)
    private void farmersexchange$saveAddedItems(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                                InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> callback) {
        if (level.isClientSide || callback.getReturnValue() != ItemInteractionResult.SUCCESS) {
            return;
        }
        Container bin = ((WorldlyContainerHolder) this).getContainer(state, level, pos);
        if (bin != null) {
            bin.setChanged();
        }
    }
}
