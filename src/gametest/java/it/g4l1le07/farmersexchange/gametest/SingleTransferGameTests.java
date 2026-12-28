package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Which slots may give a single item with Ctrl+click. The rule needs no other mod; with Inventory
 * Essentials installed a chest must work as before. The bank and the market have tests of their own
 * ({@link BankTerminalGameTests}, {@link MarketBasketGameTests}).
 */
@GameTestHolder(FarmersExchange.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SingleTransferGameTests {
    private SingleTransferGameTests() {
    }

    @GameTest(template = "empty", batch = "single_transfer_rule")
    public static void onlySlotsThatTakeTheItemBackAreAllowed(GameTestHelper helper) {
        SimpleContainer container = new SimpleContainer(new ItemStack(Items.WHEAT, 16), ItemStack.EMPTY);
        Slot result = new Slot(container, 0, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
        helper.assertTrue(!SingleTransferGuard.refuses(new Slot(container, 0, 0, 0)), "a chest slot must be allowed");
        helper.assertTrue(SingleTransferGuard.refuses(result), "a result slot must be refused");
        container.setItem(0, ItemStack.EMPTY);
        helper.assertTrue(!SingleTransferGuard.refuses(result), "an empty slot has nothing to refuse");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "single_transfer_chest")
    public static void aChestStillGivesOneItem(GameTestHelper helper) {
        if (!ModList.get().isLoaded(SingleTransferGuard.MOD_ID)) {
            helper.succeed();
            return;
        }
        ServerPlayer player = TestPlayers.join(helper);
        try {
            SimpleContainer chest = new SimpleContainer(27);
            chest.setItem(0, new ItemStack(Items.WHEAT, 16));
            ChestMenu menu = ChestMenu.threeRows(1, player.getInventory(), chest);
            player.containerMenu = menu;
            SingleTransfer.run(player, menu, menu.getSlot(0));
            helper.assertTrue(player.getInventory().countItem(Items.WHEAT) == 1 && chest.getItem(0).getCount() == 15,
                    "Ctrl+click on a chest: " + player.getInventory().countItem(Items.WHEAT) + " taken, " + chest.getItem(0) + " left");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }
}
