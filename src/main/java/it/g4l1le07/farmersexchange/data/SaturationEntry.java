package it.g4l1le07.farmersexchange.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/**
 * One entry of the {@code farmers_exchange:saturation} item data map. Every field is optional: what
 * is missing comes from the server config.
 *
 * <pre>{@code
 * "minecraft:wheat": { "threshold": 384, "min": 0.5, "recovery_per_day": 0.25, "group": "grain", "group_name": "Grain" }
 * "minecraft:hay_block": { "group": "grain", "units": 9 }
 * }</pre>
 *
 * @param threshold      pieces sold at which the price has lost half of what it can lose
 * @param min            lowest price multiplier, 0..1
 * @param recoveryPerDay share of the sold volume that disappears every in-game day, 0..1
 * @param group          products with the same group share one market
 * @param groupName      how players read the group ("Wool"): plain text or a text component.
 *                       One entry of the group is enough
 * @param units          how many pieces of its market one item is worth (a hay bale: 9 wheat),
 *                       a whole number from 1 up; empty for 1
 * @param pinned         internal, never read from or written to JSON: an entry written for the
 *                       item went into this value, so tag entries may only fill its gaps
 *                       (see FarmersExchangeDataMaps)
 */
public record SaturationEntry(
        Optional<Double> threshold,
        Optional<Double> min,
        Optional<Double> recoveryPerDay,
        Optional<String> group,
        Optional<Component> groupName,
        Optional<Integer> units,
        boolean pinned) {
    private static final Pattern GROUP_ID = Pattern.compile("[a-z0-9_./-]+");

    private static final Codec<Double> THRESHOLD = Codec.DOUBLE.validate(value ->
            value > 0 && Double.isFinite(value)
                    ? DataResult.success(value)
                    : DataResult.error(() -> "threshold must be a positive number, got " + value));
    private static final Codec<Double> SHARE = Codec.doubleRange(0, 1);
    private static final Codec<String> GROUP = Codec.STRING.validate(value ->
            GROUP_ID.matcher(value).matches()
                    ? DataResult.success(value)
                    : DataResult.error(() -> "group may only contain a-z, 0-9, '_', '.', '/' and '-', got '" + value + "'"));
    /**
     * Read as a number and checked by hand: {@code Codec.INT} would turn 1.5 into 1 without a
     * word, and a bale worth one wheat instead of nine is exactly the mistake to catch.
     */
    static final Codec<Integer> UNITS = Codec.DOUBLE.comapFlatMap(
            value -> value >= 1 && value <= Integer.MAX_VALUE && value == Math.floor(value)
                    ? DataResult.success((int) (double) value)
                    : DataResult.error(() -> "units must be a whole number of 1 or more, got " + value),
            Integer::doubleValue);

    public static final Codec<SaturationEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            THRESHOLD.optionalFieldOf("threshold").forGetter(SaturationEntry::threshold),
            SHARE.optionalFieldOf("min").forGetter(SaturationEntry::min),
            SHARE.optionalFieldOf("recovery_per_day").forGetter(SaturationEntry::recoveryPerDay),
            GROUP.optionalFieldOf("group").forGetter(SaturationEntry::group),
            ComponentSerialization.CODEC.optionalFieldOf("group_name").forGetter(SaturationEntry::groupName),
            UNITS.optionalFieldOf("units").forGetter(SaturationEntry::units)
    ).apply(instance, SaturationEntry::new));

    public SaturationEntry(Optional<Double> threshold, Optional<Double> min, Optional<Double> recoveryPerDay,
                           Optional<String> group, Optional<Component> groupName, Optional<Integer> units) {
        this(threshold, min, recoveryPerDay, group, groupName, units, false);
    }

    public SaturationEntry(Optional<Double> threshold, Optional<Double> min, Optional<Double> recoveryPerDay,
                           Optional<String> group, Optional<Component> groupName) {
        this(threshold, min, recoveryPerDay, group, groupName, Optional.empty(), false);
    }

    /** Pieces of its market one item is worth: 1 unless the entry says otherwise. */
    public int unitsOrOne() {
        return units.orElse(1);
    }

    SaturationEntry asPinned() {
        return pinned ? this : new SaturationEntry(threshold, min, recoveryPerDay, group, groupName, units, true);
    }

    /** This entry, with the fields it leaves out taken from {@code below}. */
    SaturationEntry over(SaturationEntry below) {
        return new SaturationEntry(
                threshold.or(below::threshold),
                min.or(below::min),
                recoveryPerDay.or(below::recoveryPerDay),
                group.or(below::group),
                groupName.or(below::groupName),
                units.or(below::units),
                pinned);
    }
}
