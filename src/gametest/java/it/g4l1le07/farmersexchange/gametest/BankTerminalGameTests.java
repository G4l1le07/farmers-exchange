package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A real Bank Terminal of Numismatics: what leaves the account is what reaches the player.
 * Registered from {@link GameTestRegistration} only with Numismatics (gradle property
 * {@code pack_mods_dir}).
 */
@PrefixGameTestTemplate(false)
public final class BankTerminalGameTests {
    private static final String NAMESPACE = FarmersExchange.MOD_ID;

    private BankTerminalGameTests() {
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "bank_ctrl_click")
    public static void ctrlClickCreatesNoCoins(GameTestHelper helper) {
        if (!ModList.get().isLoaded(SingleTransferGuard.MOD_ID)) {
            helper.succeed();
            return;
        }
        ServerPlayer player = TestPlayers.join(helper);
        try {
            BankTerminal bank = BankTerminal.open(player, 200);
            SingleTransfer.run(player, bank.menu(), bank.spurs());
            expectTotal(helper, player, bank, 200, "with room");

            TestPlayers.fill(player, Items.WOODEN_HOE);
            SingleTransfer.run(player, bank.menu(), bank.spurs());
            expectTotal(helper, player, bank, 200, "with a full inventory");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NAMESPACE, template = "empty", batch = "bank_shift_click")
    public static void shiftClickTakesOnlyTheCoinsThatFit(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.join(helper);
        try {
            BankTerminal bank = BankTerminal.open(player, 200);
            player.getInventory().items.set(20, new ItemStack(BankTerminal.spur(), 54));
            TestPlayers.fill(player, Items.WOODEN_HOE);

            bank.menu().clicked(0, 0, ClickType.QUICK_MOVE, player);
            helper.assertTrue(bank.balance() == 190, "10 of 64 coins fit: " + bank.balance() + " left of 200");
            expectTotal(helper, player, bank, 254, "with room for 10");

            bank.menu().clicked(0, 0, ClickType.QUICK_MOVE, player);
            helper.assertTrue(bank.balance() == 190, "no room at all: " + bank.balance() + " left of 190");

            player.getInventory().items.set(21, ItemStack.EMPTY);
            bank.menu().clicked(0, 0, ClickType.QUICK_MOVE, player);
            helper.assertTrue(bank.balance() == 126, "a free slot takes a stack of 64: " + bank.balance() + " left of 190");
            expectTotal(helper, player, bank, 254, "with a free slot");
        } finally {
            TestPlayers.remove(player);
        }
        helper.succeed();
    }

    private static void expectTotal(GameTestHelper helper, ServerPlayer player, BankTerminal bank, int total, String when) {
        int pocket = player.getInventory().countItem(BankTerminal.spur());
        int ground = TestPlayers.onTheGround(player, BankTerminal.spur());
        helper.assertTrue(bank.balance() + pocket + ground == total, when + ": " + bank.balance() + " in the bank, " + pocket
                + " in the pocket, " + ground + " on the ground, expected " + total + " in all");
    }
}
