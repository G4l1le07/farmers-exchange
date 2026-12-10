# Pagina Modrinth di Farmers' Exchange (bozza, NON pubblicata)

> **Non si usa su Modrinth (10 dic 2026).** Le regole di Modrinth (sezione 6) vietano di
> pubblicare progetti fatti in prevalenza con l'AI, e Farmers' Exchange lo è. La mod si
> distribuisce con le release di GitHub (vedi `RILASCIO.md`); il testo inglese qui sotto resta
> come descrizione riutilizzabile (README in inglese, note delle release).

Testo inglese pronto da incollare su Modrinth per la 1.1.0. Non pubblicare prima dei permessi
(scadenza 18 dic 2026). Firma: G4l1le07, senza nome e cognome.

Il corpo della pagina non contiene link: sorgenti e segnalazioni vanno nei campi "Source" e
"Issues" del progetto: `https://github.com/G4l1le07/farmers-exchange` e
`https://github.com/G4l1le07/farmers-exchange/issues` (account rinominato il 10 dic 2026).

Dipendenze verificate il 9 dic 2026 nel `neoforge.mods.toml` del jar 1.1.0; autori presi dal
`neoforge.mods.toml` dei jar in concept-dev. Gli slug Modrinth sono quelli usati in
`build.gradle` (dove c'è): gli altri vanno cercati per nome nel modulo delle dipendenze.

## Campi del progetto

| Campo | Valore |
|---|---|
| Name | Farmers' Exchange |
| URL (slug) | `farmers-exchange` |
| Summary | A seasonal market for farming modpacks: prices drop when you flood the market, recover over time and rise out of season. |
| Categories | Economy, Game Mechanics (controllare i nomi esatti nel modulo) |
| Client side | Optional |
| Server side | Required |
| License | MIT |
| Icon | `docs/icona-512.png` |
| Gallery | da `docs/immagini/`: `tooltip-vino-shift.png` (wine with Shift), `tooltip-grano.png` (price out of season), `tooltip-grano-shift.png` (a saturated market with Shift), `mercato-prezzo.png` (offers priced in any coins), `licenza-richiesta.png` (a license that needs another one), `licenza-gia-tua.png` (a license you own), `cassa.png` (the stored value of the bin) |

## Versione

| Campo | Valore |
|---|---|
| File | `farmers_exchange-neoforge-1.21.1-1.1.0.jar` |
| Version number | 1.1.0 |
| Release channel | Beta |
| Loaders | NeoForge |
| Game versions | 1.21.1 |
| Changelog | voce 1.1.0 di `CHANGELOG.md`, tradotta (sotto, "Changelog 1.1.0") |

## Dipendenze (modulo "Dependencies" della versione)

| Progetto su Modrinth | Slug | Tipo | Versione minima (mods.toml) |
|---|---|---|---|
| Serene Seasons | `serene-seasons` | Required | 10.1 |
| wd's Selling Bin | `wds-selling-bin` | Optional | 1.6 |
| Farming for Blockheads | `farming-for-blockheads` | Optional | 21.1 |
| Create: Numismatics | da cercare | Optional | 1.1 (non nel mods.toml: la mod la legge solo se c'è) |
| [Let's Do] Vinery | `lets-do-vinery` | Optional | 1.5 |
| KubeJS | da cercare | Optional | 2101 |

NeoForge 21.1.265 o più nuovo e Minecraft 1.21.1 sono nel mods.toml, non nel modulo.
Farm & Charm, Meadow, Farmer's Delight e Create Slice & Dice non sono dipendenze: la mod si
aggancia a loro solo se ci sono (guardia della crescita fuori stagione).

---

## Description

**Farmers' Exchange turns selling crops into a market.** Sell a lot of the same product and
its price drops, piece by piece. Stop selling it and the price climbs back, day after day.
There is one market per world, shared by every player.

It was made for the Cropolis modpack, but it works in any pack: prices and parameters come
from data packs, and the mod ships none.

### Features

- **Market saturation** on the Selling Bin of *wd's Selling Bin*. Every piece sold weighs on
  the market of that product, so the price already drops inside a stack sold in one go. This
  covers "sell one", "sell all" and auto-sell, hoppers included.
- **Recovery over time.** Every in-game day a share of the sold volume fades away (25% by
  default). Sleeping counts; a frozen daylight cycle freezes the market too.
- **Seasonal prices.** Out of its season a product sells for more, with a multiplier per
  product or one for everything. The new price applies as soon as the season changes, with
  no `/reload`.
- **Crates and blocks count as what they hold.** A data pack can say that a carrot crate is
  worth 9 carrots. The crate then pays exactly what 9 carrots sold together would pay, and
  afterwards a carrot is worth what it would be after 9 carrots. Packing crops into crates
  does not dodge saturation.
- **No out-of-season shortcuts.** When Serene Seasons stops crops out of season
  (`out_of_season_crop_behavior = 1`), dispensers, Create deployers and the fertilizers,
  watering cans, rich soils and sprinklers of other mods cannot grow them either. The rule
  is the one of Serene Seasons, so greenhouses and untagged crops work as before. It can be
  switched off.
- **Price in every tooltip.** One line gives the price per piece (a whole number with the
  coin icon of *Create: Numismatics*), whether the product is in season or how old a wine is,
  and how saturated the market is. Hold Shift for up to three more lines: full price and
  recovery, what the stack in your hand would pay, and the shared market.
- **The *Farming for Blockheads* market paid by value.** An offer priced in coins takes any
  coins worth as much (payment slot first, then inventory, then the *Numismatics* bank if the
  server allows it) and gives change. A shift-click buys once with all of that and repeats
  only with the coins in the payment slot. The server does the sums in the same click.
- **Licenses.** Items tied to a license show a padlock and cannot be bought without it. A
  license can be an item itself: bought at the market it is granted at once (KubeJS stage
  events fire, so FTB Quests notices); obtained some other way, it works with a right click.
- **Shared markets.** Products in the same group, such as the tomatoes of two different mods,
  share one market, so alternating them does not help.
- **API for KubeJS and Java**: season, prices, saturation, sales made by scripts
  (`FarmersExchange.recordSale('16x minecraft:wheat')`) and a season change event.

### How the price moves

```
multiplier = min + (1 - min) / (1 + volume / threshold)
```

With the defaults (threshold 256, min 0.5) a fresh market pays 100%, 75% after 256 pieces,
62.5% after 768, and never less than 50%. Each in-game day 25% of the volume fades.

### For modpack makers

Item data maps, by item or tag, in any data pack (KubeJS can generate them):

```json
// data/farmers_exchange/data_maps/item/saturation.json
{ "values": {
  "minecraft:wheat": { "threshold": 384, "min": 0.5, "recovery_per_day": 0.25 },
  "minecraft:carrot": { "group": "carrots" },
  "farmersdelight:carrot_crate": { "group": "carrots", "units": 9 }
} }

// data/farmers_exchange/data_maps/item/seasons.json
{ "values": { "minecraft:wheat": { "seasons": ["summer", "autumn"], "out_of_season_multiplier": 2 } } }

// data/farmers_exchange/data_maps/item/market_license.json
{ "values": { "bountifulfares:lemon_sapling": { "stage": "license_farmer", "name": "Farmer" } } }

// data/farmers_exchange/data_maps/item/license_grant.json
{ "values": { "mypack:license_mechanized": { "stage": "license_mechanized", "requires": "license_farmer" } } }
```

Licenses are player tags, so KubeJS stages (and FTB Quests stage rewards through KubeJS)
work out of the box, and so does `/tag <player> add license_farmer`. A fifth data map,
`aging`, prices the wine of *[Let's Do] Vinery* by its age.

A wrong value in one entry (say `"units": 1.5`) makes NeoForge skip the whole file of that
data pack, with "Could not read data map of type ..." in the log. Check the log after editing.

The full format, the config and the API are in the README of the source repository linked
on this page.

### Commands

- `/exchange market`: saturated markets (everyone).
- `/exchange market <item>`: base price, market state, current price, what a stack pays,
  season and recovery (everyone).
- `/exchange market reset <item>|all` and `/exchange season`: operators.

### Requirements

| Mod | |
|---|---|
| NeoForge 21.1.265+ for Minecraft 1.21.1 | required |
| Serene Seasons 10.1+ | required (the game says so clearly when it is missing) |
| wd's Selling Bin 1.6+ | optional: prices and saturation |
| Farming for Blockheads 21.1+ | optional: market paid by value, licenses |
| Create: Numismatics 1.1+ | optional: coin icons in prices, the bank pays at the market |
| [Let's Do] Vinery 1.5+ | optional: wine priced by age |
| KubeJS 2101+ | optional: `FarmersExchange` in every script |

Install it on the server; on clients it is recommended. A client without the mod can still
join. It buys and sells under the same rules, it just sees no prices in tooltips and no
padlocks.

### Compatibility notes

When they are installed, Farmers' Exchange changes the *Farming for Blockheads* market and
the *wd's Selling Bin* with six small mixins, each on one spot: the sell loop and the stored
value tooltip of the bin; the purchase check, the payment, the click and the price text of
the market. Seven more wrap the one growth call of *Farm & Charm* (Fertilizer, Fertilized
Farmland, Fertilized Soil), *Meadow* (Watering Can), *Farmer's Delight* (Rich Soil) and
*Create Slice & Dice* (Sprinkler) so that they respect the seasons. The server log says how
many are active ("Out-of-season growth guard: 7/7 hooks active").

Each mixin first checks that its spot looks as expected. If a future version of one of those
mods changes it, the game still starts, that feature goes back to the original behaviour and
the log says so.

If something looks wrong on the market or in the bin while Farmers' Exchange is installed,
please report it on the issue tracker linked on this page first, not to the authors of those
mods.

This is a beta. It has automatic tests (unit tests and in-game tests) and has been played in
one pack, on one machine.

### Credits

Made by G4l1le07.

Farmers' Exchange works with these mods. It includes none of their code or assets, and their
authors have nothing to do with its bugs:

- Serene Seasons, by Adubbz and Forstride
- wd's Selling Bin, by wdiscute, DayTheMagpie, Redeix and Nikdo53
- Farming for Blockheads, by BlayTheNinth
- Create: Numismatics, by IThundxr, Violet, Pink, Slimeist and Razziel
- [Let's Do] Vinery and [Let's Do] Farm & Charm, by satisfy
- [Let's Do] Meadow, by satisfy and Jason13Official
- Farmer's Delight, by vectorwing
- Create Slice & Dice, by possible_triangle
- KubeJS, by latvian.dev

The icon is original pixel art made for this mod.

### License

MIT: include it in your modpacks, change it, share it. The other mods belong to their
authors.

---

## Changelog 1.1.0

- New `units` field in the `saturation` data map: how many pieces of its market one item is
  worth (a carrot crate: 9 carrots), a whole number from 1 up, 1 when missing. One crate pays
  and weighs on the market exactly like 9 carrots sold together. Tooltip, `/exchange market`
  ("Each one counts as 9 pieces on the market") and the KubeJS API use the same sums.
- The log warns when an entry has `units` above 1 but no `group`: such an item would sell on
  a market of its own.
- Existing data packs work as before.
