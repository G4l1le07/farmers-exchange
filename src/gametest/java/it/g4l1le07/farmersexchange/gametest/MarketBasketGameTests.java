package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.compat.ffb.MarketPayment;
import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import java.util.Set;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * An offer of 16 wheat seeds for 2 emeralds on a real market of Farming for Blockheads: goods and
 * money always change hands together. Registered from {@link GameTestRegistration} only with
 * Farming for Blockheads and the Selling Bin.
 */
@PrefixGameTestTemplate(false)
public final class MarketBasketGameTests {
    private static final String NAMESPACE = FarmersExchange.MOD_ID;
    private static final ResourceLocation SIXTEEN = ResourceLocation.fromNamespaceAndPath(NAMESPACE, "market_test/sixteen");
    private static final int PAYMENT = MarketPayment.PAYMENT_SLOT;
    private static final int BASKET = 1;

    private MarketBasketGameTests() {
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "basket_ctrl_click")
    public static void ctrlClickGivesNothingForFree(GameTestHelper helper) {
        if (!ModList.get().isLoaded(SingleTransferGuard.MOD_ID)) {
            helper.succeed();
            return;
        }
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            TestPlayers.fill(player, Items.WOODEN_HOE);
            SingleTransfer.run(player, menu, menu.getSlot(BASKET));
            expect(helper, player, menu, 0, 10, "Ctrl+click with a full inventory");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ helpers

    private static MarketMenu openWith(GameTestHelper helper, ServerPlayer player, int emeralds) {
        player.getInventory().items.set(0, new ItemStack(Items.EMERALD, emeralds));
        MarketMenu menu = new MarketMenu(1, player.getInventory(), helper.absolutePos(BlockPos.ZERO),
                Set.of(ResourceLocation.fromNamespaceAndPath(NAMESPACE, "test")), Set.of());
        player.containerMenu = menu;
        menu.selectMarketEntry(SIXTEEN, false);
        helper.assertTrue(menu.getSlot(BASKET).getItem().getCount() == 16, "in the basket: " + menu.getSlot(BASKET).getItem());
        return menu;
    }

    /** Seeds and emeralds the player has, wherever they are: inventory, cursor, payment slot, ground. */
    private static void expect(GameTestHelper helper, ServerPlayer player, MarketMenu menu, int seeds, int emeralds, String when) {
        ItemStack carried = menu.getCarried();
        ItemStack payment = menu.getSlot(PAYMENT).getItem();
        int haveSeeds = player.getInventory().countItem(Items.WHEAT_SEEDS) + TestPlayers.onTheGround(player, Items.WHEAT_SEEDS)
                + (carried.is(Items.WHEAT_SEEDS) ? carried.getCount() : 0);
        int haveEmeralds = player.getInventory().countItem(Items.EMERALD) + TestPlayers.onTheGround(player, Items.EMERALD)
                + (payment.is(Items.EMERALD) ? payment.getCount() : 0);
        helper.assertTrue(haveSeeds == seeds && haveEmeralds == emeralds, when + ": " + haveSeeds + " seeds and " + haveEmeralds
                + " emeralds, expected " + seeds + " and " + emeralds);
    }
}
