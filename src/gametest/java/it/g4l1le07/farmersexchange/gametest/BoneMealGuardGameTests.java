package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The block tag {@code farmers_exchange:no_bone_meal}: the test data pack puts beetroots in it.
 * Beetroots do not grow and nothing is used up; carrots, not in the tag, grow as before. Serene
 * Seasons keeps the dev default (behavior 0), so seasons play no part here.
 */
@GameTestHolder(FarmersExchange.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BoneMealGuardGameTests {
    private static final BlockPos CROP = new BlockPos(1, 2, 1);

    private BoneMealGuardGameTests() {
    }

    @GameTest(template = "empty", batch = "no_bone_meal_hand")
    public static void bonemealFromAHandIsRefused(GameTestHelper helper) {
        byHand(helper, Items.BONE_MEAL, stack -> stack.getCount() == 8);
    }

    @GameTest(template = "empty", batch = "no_bone_meal_compost")
    public static void compostIsRefused(GameTestHelper helper) {
        if (ModList.get().isLoaded("farm_and_charm")) {
            byHand(helper, item("farm_and_charm", "compost"), stack -> stack.getDamageValue() == 0);
        } else {
            helper.succeed();
        }
    }

    @GameTest(template = "empty", batch = "no_bone_meal_dispenser")
    public static void bonemealFromADispenserIsRefused(GameTestHelper helper) {
        for (Block crop : new Block[] {Blocks.BEETROOTS, Blocks.CARROTS}) {
            boolean refused = crop == Blocks.BEETROOTS;
            plant(helper, crop);
            BlockPos at = CROP.west();
            helper.setBlock(at, Blocks.AIR);
            helper.setBlock(at, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
            DispenserBlockEntity dispenser = helper.getBlockEntity(at);
            dispenser.setItem(0, new ItemStack(Items.BONE_MEAL, 8));
            for (int i = 0; i < 4; i++) {
                helper.getBlockState(at).tick(helper.getLevel(), helper.absolutePos(at), helper.getLevel().random);
            }
            int left = dispenser.getItem(0).getCount();
            helper.assertTrue(refused == (age(helper) == 0), crop + " with a dispenser: age " + age(helper));
            helper.assertTrue(refused == (left == 8), crop + " with a dispenser: " + left + " bone meal left of 8");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "no_bone_meal_can")
    public static void theWateringCanGrowsNothing(GameTestHelper helper) {
        if (!ModList.get().isLoaded("meadow")) {
            helper.succeed();
            return;
        }
        ServerPlayer player = TestPlayers.join(helper);
        try {
            var water = Class.forName("net.satisfy.meadow.core.item.WateringCanItem")
                    .getMethod("useOnFertilizable", ItemStack.class, Level.class, BlockPos.class, Player.class);
            for (Block crop : new Block[] {Blocks.BEETROOTS, Blocks.CARROTS}) {
                plant(helper, crop);
                for (int i = 0; i < 4; i++) {
                    water.invoke(null, new ItemStack(item("meadow", "watering_can")), helper.getLevel(), helper.absolutePos(CROP), player);
                }
                helper.assertTrue((crop == Blocks.BEETROOTS) == (age(helper) == 0), crop + " with the watering can: age " + age(helper));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ helpers

    private static void byHand(GameTestHelper helper, Item item, Predicate<ItemStack> unused) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            for (Block crop : new Block[] {Blocks.BEETROOTS, Blocks.CARROTS}) {
                boolean refused = crop == Blocks.BEETROOTS;
                plant(helper, crop);
                ItemStack stack = new ItemStack(item, 8);
                if (stack.isDamageableItem()) {
                    stack.setCount(1);
                }
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                BlockPos pos = helper.absolutePos(CROP);
                for (int i = 0; i < 4; i++) {
                    stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false)));
                }
                helper.assertTrue(refused == (age(helper) == 0), crop + " with " + item + ": age " + age(helper));
                helper.assertTrue(refused == unused.test(stack), crop + " with " + item + ": left " + stack + ", damage " + stack.getDamageValue());
            }
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    private static void plant(GameTestHelper helper, Block crop) {
        helper.setBlock(CROP.below(), Blocks.FARMLAND);
        helper.setBlock(CROP, crop.defaultBlockState());
    }

    private static int age(GameTestHelper helper) {
        BlockState state = helper.getBlockState(CROP);
        return state.getBlock() instanceof CropBlock crop ? crop.getAge(state) : -1;
    }

    private static Item item(String mod, String name) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(mod, name));
    }
}
