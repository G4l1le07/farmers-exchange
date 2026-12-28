package it.g4l1le07.farmersexchange.season;

import it.g4l1le07.farmersexchange.FarmersExchange;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Plants that take no bone meal: those in the block tag {@code farmers_exchange:no_bone_meal},
 * empty in this mod and filled by a data pack. They grow only on their own, in any season.
 *
 * <p>Bone meal from a hand, a dispenser or a machine goes through {@link BonemealEvent} and is
 * refused without being used up. The Compost of Farm & Charm leaves those plants out of the ones it
 * works on ({@code mixin.farmandcharm.FertilizerTargetsMixin}); its Fertilized Soil under a
 * pitchfork, the Watering Can of Meadow and the Sprinkler of Slice & Dice ask {@link #mayGrow}.
 * Random ticks, soils that grow crops by themselves, scarecrows and bees are not concerned.
 */
public final class BoneMealGuard {
    public static final TagKey<Block> NO_BONE_MEAL =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(FarmersExchange.MOD_ID, "no_bone_meal"));

    private BoneMealGuard() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, BonemealEvent.class, event -> {
            if (!accepts(event.getState())) {
                event.setSuccessful(false);
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event ->
                FarmersExchange.LOGGER.info("Bone meal: refused by {} blocks (block tag {})",
                        BuiltInRegistries.BLOCK.getTag(NO_BONE_MEAL).map(blocks -> blocks.size()).orElse(0), NO_BONE_MEAL.location()));
    }

    /** False for a plant that takes no bone meal. */
    public static boolean accepts(BlockState state) {
        return !state.is(NO_BONE_MEAL);
    }

    /** For what works like bone meal without being it: the plant must take bone meal and be in season. */
    public static boolean mayGrow(Level level, BlockPos pos, BlockState state) {
        return accepts(state) && OutOfSeasonGrowth.mayGrow(level, pos, state);
    }
}
