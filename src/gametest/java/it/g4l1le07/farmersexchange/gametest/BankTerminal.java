package it.g4l1le07.farmersexchange.gametest;

import java.lang.reflect.InvocationTargetException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;

/** The account of a player and the menu of the Bank Terminal of Numismatics, by reflection: the build does not have the mod. */
record BankTerminal(Object account, AbstractContainerMenu menu) {
    static BankTerminal open(ServerPlayer player, int balance) {
        try {
            Object manager = Class.forName("dev.ithundxr.createnumismatics.Numismatics").getField("BANK").get(null);
            Object account = manager.getClass().getMethod("getAccount", net.minecraft.world.entity.player.Player.class).invoke(manager, player);
            account.getClass().getMethod("setBalance", int.class).invoke(account, balance);
            AbstractContainerMenu menu = ((MenuProvider) account).createMenu(1, player.getInventory(), player);
            player.containerMenu = menu;
            return new BankTerminal(account, menu);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    int balance() {
        try {
            return (int) account.getClass().getMethod("getBalance").invoke(account);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The slot of the smallest coin: the first one. */
    Slot spurs() {
        return menu.getSlot(0);
    }

    static Item spur() {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("numismatics", "spur"));
    }
}
