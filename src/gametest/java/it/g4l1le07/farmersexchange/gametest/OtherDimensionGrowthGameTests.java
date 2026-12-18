package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.config.FarmersExchangeConfig;
import it.g4l1le07.farmersexchange.season.SereneSeasonsFertility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Crops in the Nether and the End, dimensions without seasons in Serene Seasons: a crop with a
 * season tag follows the calendar of the Overworld, on random ticks and with bone meal; greenhouse
 * glass still lets it grow; nether wart, a year-round crop in the default tags of Serene Seasons,
 * grows as before. Carrots are spring and autumn crops in those tags.
 *
 * <p>The crop is placed far from spawn in the other dimension, in a chunk forced while the test
 * runs, next to a glowstone (crops need light). The light needs a few ticks, so the checks run
 * after a delay. Random ticks are called directly, with a fixed seed. As in
 * {@link GrowthGuardGameTests}, each test has a batch of its own and puts back the settings.
 */
@GameTestHolder(FarmersExchange.MOD_ID)
@PrefixGameTestTemplate(false)
@SuppressWarnings("deprecation")
public final class OtherDimensionGrowthGameTests {
    private static final String BATCH = "other_dimension_growth";
    private static final BlockPos CROP = new BlockPos(4104, 100, 4104);
    private static final int LIGHT_DELAY = 40;
    private static final int RANDOM_TICKS = 300;
    private static final TagKey<Block> YEAR_ROUND =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("sereneseasons", "year_round_crops"));

    private OtherDimensionGrowthGameTests() {
    }

    @GameTest(template = "empty", batch = BATCH + "_1", timeoutTicks = 200)
    public static void netherInSeasonGrowsOnRandomTicks(GameTestHelper helper) {
        ServerLevel nether = setUp(helper, Level.NETHER, "mid_spring", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), false);
        helper.runAfterDelay(LIGHT_DELAY, () -> {
            checkLight(helper, nether);
            int age = randomTicks(nether);
            tearDown(nether);
            helper.assertTrue(age > 0, "carrots in season in the Nether did not grow on random ticks");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH + "_2", timeoutTicks = 200)
    public static void netherOutOfSeasonSkipsRandomTicks(GameTestHelper helper) {
        ServerLevel nether = setUp(helper, Level.NETHER, "mid_summer", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), false);
        helper.runAfterDelay(LIGHT_DELAY, () -> {
            checkLight(helper, nether);
            int age = randomTicks(nether);
            tearDown(nether);
            helper.assertTrue(age == 0, "carrots out of season in the Nether grew to age " + age + " on random ticks");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH + "_3", timeoutTicks = 200)
    public static void netherOutOfSeasonRefusesBoneMeal(GameTestHelper helper) {
        ServerLevel nether = setUp(helper, Level.NETHER, "mid_summer", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), false);
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL, 4);
        boolean used = BoneMealItem.growCrop(boneMeal, nether, CROP);
        int age = cropAge(nether);
        tearDown(nether);
        helper.assertTrue(!used && age == 0 && boneMeal.getCount() == 4,
                "bone meal on carrots out of season in the Nether: used " + used + ", age " + age);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = BATCH + "_4", timeoutTicks = 200)
    public static void netherGreenhouseGlassLetsItGrow(GameTestHelper helper) {
        ServerLevel nether = setUp(helper, Level.NETHER, "mid_summer", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), true);
        helper.runAfterDelay(LIGHT_DELAY, () -> {
            checkLight(helper, nether);
            int ticked = randomTicks(nether);
            nether.setBlock(CROP, Blocks.CARROTS.defaultBlockState(), Block.UPDATE_ALL);
            boolean used = BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL, 4), nether, CROP);
            int boneMealed = cropAge(nether);
            tearDown(nether);
            helper.assertTrue(ticked > 0, "carrots under glass in the Nether did not grow on random ticks");
            helper.assertTrue(used && boneMealed > 0, "bone meal on carrots under glass in the Nether: used " + used);
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH + "_5", timeoutTicks = 200)
    public static void netherWartIsNotTouched(GameTestHelper helper) {
        helper.assertTrue(Blocks.NETHER_WART.defaultBlockState().is(YEAR_ROUND),
                "nether wart is not a year-round crop in these tags: the test expects the default tags");
        ServerLevel nether = setUp(helper, Level.NETHER, "mid_summer", Blocks.SOUL_SAND, Blocks.NETHER_WART.defaultBlockState(), false);
        RandomSource random = RandomSource.create(1);
        for (int i = 0; i < RANDOM_TICKS; i++) {
            nether.getBlockState(CROP).randomTick(nether, CROP, random);
        }
        int age = nether.getBlockState(CROP).getValue(NetherWartBlock.AGE);
        tearDown(nether);
        helper.assertTrue(age > 0, "nether wart did not grow on random ticks in summer");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = BATCH + "_6", timeoutTicks = 200)
    public static void endOutOfSeasonDoesNotGrow(GameTestHelper helper) {
        ServerLevel end = setUp(helper, Level.END, "mid_summer", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), false);
        helper.runAfterDelay(LIGHT_DELAY, () -> {
            checkLight(helper, end);
            int ticked = randomTicks(end);
            boolean used = BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL, 4), end, CROP);
            int boneMealed = cropAge(end);
            tearDown(end);
            helper.assertTrue(ticked == 0, "carrots out of season in the End grew to age " + ticked + " on random ticks");
            helper.assertTrue(!used && boneMealed == 0, "bone meal on carrots out of season in the End: used " + used);
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH + "_7", timeoutTicks = 200)
    public static void endInSeasonGrows(GameTestHelper helper) {
        ServerLevel end = setUp(helper, Level.END, "mid_autumn", Blocks.FARMLAND, Blocks.CARROTS.defaultBlockState(), false);
        helper.runAfterDelay(LIGHT_DELAY, () -> {
            checkLight(helper, end);
            int ticked = randomTicks(end);
            end.setBlock(CROP, Blocks.CARROTS.defaultBlockState(), Block.UPDATE_ALL);
            boolean used = BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL, 4), end, CROP);
            int boneMealed = cropAge(end);
            tearDown(end);
            helper.assertTrue(ticked > 0, "carrots in season in the End did not grow on random ticks");
            helper.assertTrue(used && boneMealed > 0, "bone meal on carrots in season in the End: used " + used);
            helper.succeed();
        });
    }

    /**
     * Overworld season, Serene Seasons' "Can't grow", the guard on, and the plant in the other
     * dimension: soil below, glowstone beside, air up to 17 blocks above (greenhouse glass is
     * looked for up to 16), glass 3 blocks above when asked.
     */
    private static ServerLevel setUp(GameTestHelper helper, ResourceKey<Level> dimension, String subSeason, Block soil,
                                     BlockState plant, boolean glass) {
        MinecraftServer server = helper.getLevel().getServer();
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(), "season set " + subSeason);
        GrowthGuardGameTests.setBehavior(1);
        FarmersExchangeConfig.setOutOfSeasonGrowthGuard(true);
        ServerLevel level = server.getLevel(dimension);
        helper.assertTrue(level != null, "dimension not loaded: " + dimension.location());
        helper.assertTrue(SereneSeasonsFertility.followsOverworldCalendar(level),
                dimension.location() + " does not follow the Overworld calendar: is it in whitelisted_dimensions?");
        level.setChunkForced(CROP.getX() >> 4, CROP.getZ() >> 4, true);
        clear(level);
        level.setBlock(CROP.below(), soil.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(CROP.east(), Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(CROP, plant, Block.UPDATE_ALL);
        if (glass) {
            level.setBlock(CROP.above(3), Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
        }
        return level;
    }

    private static void tearDown(ServerLevel level) {
        clear(level);
        level.setChunkForced(CROP.getX() >> 4, CROP.getZ() >> 4, false);
        GrowthGuardGameTests.setBehavior(0);
        FarmersExchangeConfig.setOutOfSeasonGrowthGuard(true);
    }

    private static void clear(ServerLevel level) {
        for (BlockPos pos : BlockPos.betweenClosed(CROP.offset(-1, -1, -1), CROP.offset(1, 17, 1))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private static void checkLight(GameTestHelper helper, ServerLevel level) {
        int light = level.getRawBrightness(CROP, 0);
        helper.assertTrue(light >= 9, "too dark for crops at the test spot: light " + light);
    }

    /** Random ticks on the crop, with a fixed seed; the age reached. */
    private static int randomTicks(ServerLevel level) {
        RandomSource random = RandomSource.create(1);
        for (int i = 0; i < RANDOM_TICKS; i++) {
            level.getBlockState(CROP).randomTick(level, CROP, random);
        }
        return cropAge(level);
    }

    private static int cropAge(ServerLevel level) {
        BlockState state = level.getBlockState(CROP);
        return state.getBlock() instanceof CropBlock crop ? crop.getAge(state) : -1;
    }
}
