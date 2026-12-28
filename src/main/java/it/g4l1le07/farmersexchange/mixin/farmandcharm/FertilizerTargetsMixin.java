package it.g4l1le07.farmersexchange.mixin.farmandcharm;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.g4l1le07.farmersexchange.season.BoneMealGuard;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The Compost of Farm & Charm first lists the plants around the block it is used on, then grows
 * some of them. Plants that take no bone meal are left out of the list, so with only those around
 * the Compost is not used up. Applied only when Farm & Charm is installed and the method still has
 * exactly one such call, see FarmersExchangeMixinPlugin.
 */
@Pseudo
@Mixin(targets = "net.satisfy.farm_and_charm.core.item.FertilizerItem", remap = false)
public abstract class FertilizerTargetsMixin {
    @WrapOperation(
            method = "useOn",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
            require = 0)
    private boolean farmersexchange$onlyPlantsThatTakeBoneMeal(List<Object> targets, Object pos, Operation<Boolean> original,
                                                               @Local BlockState state) {
        return BoneMealGuard.accepts(state) && original.call(targets, pos);
    }
}
