package it.g4l1le07.farmersexchange.mixin.farmandcharm;

import it.g4l1le07.farmersexchange.season.OutOfSeasonGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Scarecrow of Farm & Charm gives the crops around it extra random ticks by calling
 * {@code randomTick} of the crop itself (a lambda inside tick), which Serene Seasons does not see:
 * out of season the crop is skipped. Applied only when Farm & Charm is installed and the lambda is
 * still there, see FarmersExchangeMixinPlugin.
 */
@Pseudo
@Mixin(targets = "net.satisfy.farm_and_charm.core.block.entity.ScarecrowBlockEntity", remap = false)
public abstract class ScarecrowBlockEntityMixin {
    @Inject(method = "lambda$tick$0", at = @At("HEAD"), cancellable = true, require = 0)
    private static void farmersexchange$guardGrowth(ServerLevel level, BlockPos pos, CallbackInfo callback) {
        if (!OutOfSeasonGrowth.mayGrow(level, pos, level.getBlockState(pos))) {
            callback.cancel();
        }
    }
}
