package it.g4l1le07.farmersexchange.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.g4l1le07.farmersexchange.season.OutOfSeasonGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A bee with nectar grows the crop it flies over by setting the next block state itself, which
 * Serene Seasons does not see. Out of season the crop does not count as one bees can grow.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.Bee$BeeGrowCropGoal")
public abstract class BeeGrowCropGoalMixin {
    @Shadow
    @Final
    Bee this$0;

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"),
            require = 0)
    private boolean farmersexchange$guardGrowth(BlockState state, TagKey<Block> growables, Operation<Boolean> original,
                                                @Local BlockPos pos) {
        return original.call(state, growables) && OutOfSeasonGrowth.mayGrow(this$0.level(), pos, state);
    }
}
