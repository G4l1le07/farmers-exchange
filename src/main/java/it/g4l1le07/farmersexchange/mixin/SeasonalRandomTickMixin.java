package it.g4l1le07.farmersexchange.mixin;

import it.g4l1le07.farmersexchange.season.OutOfSeasonGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Random ticks of crops outside the Overworld. Serene Seasons stops out-of-season crops on their
 * random ticks from the same method, but only in dimensions with seasons; in the Nether and the
 * End this skips the tick of a crop out of season in the Overworld calendar, see
 * {@link OutOfSeasonGrowth#mayGrowOnRandomTick}. Minecraft's own class: always applied.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class SeasonalRandomTickMixin {
    @Shadow
    protected abstract BlockState asState();

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void farmersexchange$overworldCalendar(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!OutOfSeasonGrowth.mayGrowOnRandomTick(level, pos, asState())) {
            ci.cancel();
        }
    }
}
