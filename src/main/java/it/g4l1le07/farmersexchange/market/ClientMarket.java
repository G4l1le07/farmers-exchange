package it.g4l1le07.farmersexchange.market;

import it.g4l1le07.farmersexchange.aging.AgePricing;
import it.g4l1le07.farmersexchange.api.FarmSeason;
import it.g4l1le07.farmersexchange.config.FarmersExchangeConfig;
import it.g4l1le07.farmersexchange.data.FarmersExchangeDataMaps;
import it.g4l1le07.farmersexchange.market.MarketDirectory.Market;
import it.g4l1le07.farmersexchange.network.SyncedMarket;
import it.g4l1le07.farmersexchange.price.PriceInfo;
import it.g4l1le07.farmersexchange.price.PriceSources;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The market as a client sees it, to show prices. The server sends the multiplier of every
 * saturated product (see {@link SyncedMarket}); the saturation parameters arrive with the synced
 * data map and server config. The curve can be inverted, so multiplier and parameters give the
 * volume, and the volume gives the rest: the price of a whole stack sold piece by piece and the
 * days the market needs to recover. Within a unit of what the server pays: only the server knows
 * the fraction carried between sales.
 *
 * <p>No client-only types: usable anywhere, game tests included. Synchronized: tooltips, scripts
 * and other mods may ask from different threads.
 */
public final class ClientMarket {
    private static MarketDirectory directory = new MarketDirectory(false);

    private ClientMarket() {
    }

    /** The data map, the server config or the server changed: work the parameters out again. */
    public static synchronized void invalidate() {
        directory = new MarketDirectory(false);
    }

    /** The market the item sells on, as this client knows it. */
    public static synchronized Market market(Item item) {
        return directory.of(item);
    }

    /**
     * Share of the base price the next piece of the item's market gets, as last reported by the
     * server: the state of the market, the same for every item that sells on it.
     */
    public static double multiplier(Item item) {
        return FarmersExchangeConfig.saturationActive() ? SyncedMarket.multiplier(item) : 1;
    }

    /**
     * Share of its base price the next piece of this item gets: {@link #multiplier} for a single
     * piece, a little less for an item worth several pieces of its market (a hay bale).
     */
    public static synchronized double unitMultiplier(Item item) {
        if (!FarmersExchangeConfig.saturationActive()) {
            return 1;
        }
        return SaturationModel.meanMultiplier(volume(item), directory.units(item), directory.of(item).params());
    }

    /** Pieces weighing on the market of the item, worked out from its multiplier. */
    public static synchronized double volume(Item item) {
        double multiplier = multiplier(item);
        return multiplier >= 1 ? 0 : SaturationModel.volumeAt(multiplier, directory.of(item).params());
    }

    /** What the stack would pay sold now, piece by piece. */
    public static synchronized long quote(ItemStack stack, int basePrice) {
        if (stack.isEmpty() || basePrice <= 0) {
            return 0;
        }
        if (!FarmersExchangeConfig.saturationActive()) {
            return (long) basePrice * stack.getCount();
        }
        Item item = stack.getItem();
        Market market = directory.of(item);
        return MarketState.sale(volume(item), 0, basePrice, directory.units(item), stack.getCount(), market.params()).paid();
    }

    /**
     * Everything a tooltip shows about the stack.
     *
     * @param currentSeason the season now, or null when it is not known (menus)
     */
    public static synchronized PriceInfo priceInfo(ItemStack stack, int basePrice, @Nullable FarmSeason currentSeason) {
        Item item = stack.getItem();
        SaturationParams params = directory.of(item).params();
        double multiplier = multiplier(item);
        double volume = volume(item);
        List<FarmSeason> seasons = FarmersExchangeDataMaps.seasonsOf(item);
        return new PriceInfo(
                basePrice,
                multiplier,
                PriceInfo.SeasonState.of(seasons, currentSeason),
                seasons,
                stack.getCount(),
                quote(stack, basePrice),
                SaturationModel.daysUntil(volume, SaturationModel.ALMOST_FULL, params),
                SaturationModel.daysUntil(volume, SaturationModel.FULL, params),
                AgePricing.info(stack, AgePricing.currentLevel(), PriceSources.seasonalPrice(stack)),
                basePrice * unitMultiplier(item));
    }
}
