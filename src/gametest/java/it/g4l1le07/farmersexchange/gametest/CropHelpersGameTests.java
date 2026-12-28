package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.config.FarmersExchangeConfig;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What makes crops grow without bone meal: the bees of Minecraft and the Scarecrow of Farm & Charm.
 * Carrots (spring and autumn crops) stay as they are in summer, grow in spring, and grow in summer
 * under greenhouse glass. Season and settings are global, so each test has a batch of its own.
 */
@GameTestHolder(FarmersExchange.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CropHelpersGameTests {
    private static final String BATCH = "crop_helpers";
    private static final BlockPos CROP = new BlockPos(1, 2, 1);
    private static final BlockPos SCARECROW = new BlockPos(0, 2, 0);

    private CropHelpersGameTests() {
    }

    @GameTest(template = "empty", batch = BATCH + "_bee_1")
    public static void beesGrowNothingOutOfSeason(GameTestHelper helper) {
        check(helper, "mid_summer", false, false, CropHelpersGameTests::bee);
    }

    @GameTest(template = "empty", batch = BATCH + "_bee_2")
    public static void beesGrowCropsInSeason(GameTestHelper helper) {
        check(helper, "mid_spring", false, true, CropHelpersGameTests::bee);
    }

    @GameTest(template = "empty", batch = BATCH + "_bee_3")
    public static void beesGrowCropsUnderGlass(GameTestHelper helper) {
        check(helper, "mid_summer", true, true, CropHelpersGameTests::bee);
    }

    @GameTest(template = "empty", batch = BATCH + "_scarecrow_1")
    public static void theScarecrowGrowsNothingOutOfSeason(GameTestHelper helper) {
        if (!ModList.get().isLoaded("farm_and_charm")) {
            helper.succeed();
            return;
        }
        check(helper, "mid_summer", false, false, CropHelpersGameTests::scarecrow);
    }

    @GameTest(template = "empty", batch = BATCH + "_scarecrow_2")
    public static void theScarecrowGrowsCropsInSeason(GameTestHelper helper) {
        if (!ModList.get().isLoaded("farm_and_charm")) {
            helper.succeed();
            return;
        }
        check(helper, "mid_spring", false, true, CropHelpersGameTests::scarecrow);
    }

    @GameTest(template = "empty", batch = BATCH + "_scarecrow_3")
    public static void theScarecrowGrowsCropsUnderGlass(GameTestHelper helper) {
        if (!ModList.get().isLoaded("farm_and_charm")) {
            helper.succeed();
            return;
        }
        check(helper, "mid_summer", true, true, CropHelpersGameTests::scarecrow);
    }

    // ------------------------------------------------------------------ helpers

    private static void check(GameTestHelper helper, String subSeason, boolean glass, boolean grows, Consumer<GameTestHelper> worker) {
        MinecraftServer server = helper.getLevel().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "season set " + subSeason);
        GrowthGuardGameTests.setBehavior(1);
        FarmersExchangeConfig.setOutOfSeasonGrowthGuard(true);
        int age;
        try {
            helper.setBlock(CROP.below(), Blocks.FARMLAND);
            helper.setBlock(CROP, Blocks.CARROTS.defaultBlockState());
            if (glass) {
                helper.setBlock(CROP.above(3), Blocks.GLASS);
            }
            worker.accept(helper);
            BlockState state = helper.getBlockState(CROP);
            age = state.getBlock() instanceof CropBlock crop ? crop.getAge(state) : -1;
        } finally {
            GrowthGuardGameTests.setBehavior(0);
        }
        helper.assertTrue(grows ? age > 0 : age == 0, "carrots in " + subSeason + (glass ? " under glass" : "") + ": age " + age);
        helper.succeed();
    }

    /** A bee right above the crop, whose growing goal runs many times. */
    private static void bee(GameTestHelper helper) {
        Bee bee = EntityType.BEE.create(helper.getLevel());
        BlockPos pos = helper.absolutePos(CROP.above());
        bee.moveTo(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5);
        Goal goal = bee.goalSelector.getAvailableGoals().stream().map(WrappedGoal::getGoal)
                .filter(candidate -> candidate.getClass().getName().endsWith("$BeeGrowCropGoal")).findFirst().orElseThrow();
        for (int i = 0; i < 600; i++) {
            goal.tick();
        }
    }

    /** A Scarecrow next to the crop, whose growth interval runs out many times. */
    private static void scarecrow(GameTestHelper helper) {
        helper.setBlock(SCARECROW, BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("farm_and_charm", "scarecrow")));
        BlockEntity scarecrow = helper.getBlockEntity(SCARECROW);
        CompoundTag due = new CompoundTag();
        due.putLong("NextGrowthTime", 1);
        try {
            Method tick = scarecrow.getClass().getMethod("tick", Level.class, BlockEntity.class);
            for (int i = 0; i < 300; i++) {
                scarecrow.loadWithComponents(due, helper.getLevel().registryAccess());
                tick.invoke(null, helper.getLevel(), scarecrow);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
