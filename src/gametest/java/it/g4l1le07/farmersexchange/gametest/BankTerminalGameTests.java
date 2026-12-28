package it.g4l1le07.farmersexchange.gametest;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.compat.inventoryessentials.SingleTransferGuard;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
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

    private static void expectTotal(GameTestHelper helper, ServerPlayer player, BankTerminal bank, int total, String when) {
        int pocket = player.getInventory().countItem(BankTerminal.spur());
        int ground = TestPlayers.onTheGround(player, BankTerminal.spur());
        helper.assertTrue(bank.balance() + pocket + ground == total, when + ": " + bank.balance() + " in the bank, " + pocket
                + " in the pocket, " + ground + " on the ground, expected " + total + " in all");
    }
}
