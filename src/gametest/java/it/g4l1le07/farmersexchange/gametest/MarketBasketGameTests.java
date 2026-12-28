package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.compat.ffb.FfbCompat;
import it.g4l1le07.farmersexchange.compat.ffb.MarketBasket;
import it.g4l1le07.farmersexchange.compat.ffb.MarketPayment;
import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import java.util.List;
import java.util.Set;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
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
    private static final int BASKET = MarketBasket.BASKET_SLOT;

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

    // ------------------------------------------------------------- all that is paid

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "basket_clicks")
    public static void anyClickGivesTheWholeStack(GameTestHelper helper) {
        record Click(String name, int button, ClickType type) {
        }
        for (Click click : List.of(new Click("left click", 0, ClickType.PICKUP), new Click("right click", 1, ClickType.PICKUP),
                new Click("drop key", 0, ClickType.THROW), new Click("Ctrl+drop key", 1, ClickType.THROW),
                new Click("number key", 5, ClickType.SWAP), new Click("Shift+click", 0, ClickType.QUICK_MOVE))) {
            ServerPlayer player = TestPlayers.join(helper);
            try {
                MarketMenu menu = openWith(helper, player, 2);
                menu.clicked(BASKET, click.button(), click.type(), player);
                expect(helper, player, menu, 16, 0, click.name());
            } finally {
                TestPlayers.remove(player);
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "basket_cursor")
    public static void theCursorTakesTheWholeStackOrNothing(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.setCarried(new ItemStack(Items.WHEAT_SEEDS, 48));
            menu.clicked(BASKET, 1, ClickType.PICKUP, player);
            expect(helper, player, menu, 64, 8, "16 seeds on top of 48");
            menu.setCarried(new ItemStack(Items.WHEAT_SEEDS, 49));
            menu.clicked(BASKET, 0, ClickType.PICKUP, player);
            expect(helper, player, menu, 49, 8, "no room for 16 on top of 49");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "basket_shift_room")
    public static void shiftClickNeedsRoomForTheWholeStack(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            player.getInventory().items.set(20, new ItemStack(Items.WHEAT_SEEDS, 54));
            TestPlayers.fill(player, Items.WOODEN_HOE);
            menu.clicked(BASKET, 0, ClickType.QUICK_MOVE, player);
            expect(helper, player, menu, 54, 10, "room for 10 of 16");

            // 6 more in another stack: 16 in all, without a free slot
            player.getInventory().items.set(21, new ItemStack(Items.WHEAT_SEEDS, 58));
            menu.clicked(BASKET, 0, ClickType.QUICK_MOVE, player);
            expect(helper, player, menu, 128, 8, "room for 16 in two stacks");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    // --------------------------------------------------------- coins in the payment slot

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "payment_log_out")
    public static void loggingOutSavesTheCoinsInThePaymentSlot(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.selectMarketEntry(SIXTEEN, true);
            helper.assertTrue(menu.getSlot(PAYMENT).getItem().getCount() == 10, "in the payment slot: " + menu.getSlot(PAYMENT).getItem());

            TestPlayers.logOut(player);
            helper.assertTrue(TestPlayers.saved(player, "minecraft:emerald") == 10,
                    "saved with the player: " + TestPlayers.saved(player, "minecraft:emerald") + " emeralds of 10");
            expect(helper, player, menu, 0, 10, "after leaving, once and only once");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "payment_log_out_full")
    public static void loggingOutWithAFullInventoryDropsTheCoins(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.selectMarketEntry(SIXTEEN, true);
            TestPlayers.fill(player, Items.WOODEN_HOE);
            TestPlayers.logOut(player);
            helper.assertTrue(TestPlayers.onTheGround(player, Items.EMERALD) == 10,
                    "on the ground: " + TestPlayers.onTheGround(player, Items.EMERALD) + " emeralds of 10");
            expect(helper, player, menu, 0, 10, "after leaving with a full inventory");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "payment_server_stop")
    public static void aStoppingServerSavesTheCoinsInThePaymentSlot(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.selectMarketEntry(SIXTEEN, true);
            // what the server does when it stops: the event, then every player is saved
            TestPlayers.whileListed(player, () -> {
                FfbCompat.returnPayments(player.server);
                player.server.getPlayerList().saveAll();
            });
            helper.assertTrue(TestPlayers.saved(player, "minecraft:emerald") == 10,
                    "saved with the player: " + TestPlayers.saved(player, "minecraft:emerald") + " emeralds of 10");
            // the log out event may still come
            TestPlayers.logOut(player);
            expect(helper, player, menu, 0, 10, "after the server stopped, once and only once");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "payment_death")
    public static void dyingDropsTheCoinsWithTheRest(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.selectMarketEntry(SIXTEEN, true);
            player.die(player.damageSources().generic());
            helper.assertTrue(TestPlayers.onTheGround(player, Items.EMERALD) == 10,
                    "dropped at death: " + TestPlayers.onTheGround(player, Items.EMERALD) + " emeralds of 10");
            // what the respawn does with the menu left open
            menu.removed(player);
            expect(helper, player, menu, 0, 10, "after the menu closed, once and only once");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "payment_close")
    public static void closingTheMarketStillGivesTheCoinsBack(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            MarketMenu menu = openWith(helper, player, 10);
            menu.selectMarketEntry(SIXTEEN, true);
            menu.removed(player);
            helper.assertTrue(player.getInventory().countItem(Items.EMERALD) == 10, "back in the inventory: "
                    + player.getInventory().countItem(Items.EMERALD));
            expect(helper, player, menu, 0, 10, "after closing");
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
