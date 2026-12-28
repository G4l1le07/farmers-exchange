<img src="docs/icona-512.png" alt="Icona di Farmers' Exchange" width="96" align="right">

# Farmers' Exchange

Mercato stagionale per modpack agricoli, per Minecraft 1.21.1 con NeoForge.

Vendere tanto dello stesso prodotto ne abbassa il prezzo, pezzo per pezzo. Il prezzo poi
risale da solo, giorno dopo giorno. Il mercato è uno per mondo e vale per tutti i
giocatori. La mod legge la stagione da Serene Seasons, mostra il prezzo vero nei
tooltip, fa pagare a valore il mercato di Farming for Blockheads e può chiudere con una
licenza alcuni suoi articoli.

Nata per il modpack Cropolis, funziona in qualunque pack: prezzi e parametri vengono dai
datapack, la mod non ne contiene (solo un tag vuoto). Versione 1.1.3, canale Beta.

Developed with AI assistance.

Farmers' Exchange is not affiliated with, endorsed or supported by Farming for Blockheads or Let's Do. Please report any issue here, not to them.

Sorgenti: https://github.com/G4l1le07/farmers-exchange. Problemi e richieste: https://github.com/G4l1le07/farmers-exchange/issues.
Il jar si scarica dalle release di GitHub: https://github.com/G4l1le07/farmers-exchange/releases (la mod non è su Modrinth).

![Tooltip con Shift: prezzo, stagione, calo del mercato](docs/immagini/tooltip-vino-shift.png)

## Cosa fa

- **Saturazione del mercato.** Ogni pezzo venduto al Selling Bin di wd's Selling Bin
  pesa sul mercato di quel prodotto: il prezzo cala già dentro uno stack venduto in un
  colpo. Vale per "vendi uno", "vendi tutto" e auto-vendita (anche con una tramoggia).
- **Recupero.** Ogni giorno di gioco sparisce una quota del volume venduto (25% di
  default): il prezzo torna verso il pieno.
- **Stagione.** Fuori stagione un prodotto vale di più (moltiplicatore della data map o
  della config), subito, senza `/reload`.
- **Niente scorciatoie fuori stagione.** Se Serene Seasons non fa crescere le colture fuori
  stagione (`out_of_season_crop_behavior = 1`), non le fanno crescere nemmeno dispenser,
  deployer, concimi, annaffiatoi, terricci e irrigatori di altre mod (elenco in "Agganci ad
  altre mod"), né lo spaventapasseri di Farm & Charm e le api (dalla 1.1.3). Stessa regola di Serene Seasons: serra e colture senza tag come prima.
  Fuori dall'Overworld (Nether, End e altre dimensioni senza stagioni, dove Serene Seasons fa
  crescere tutto tutto l'anno) una coltura con un tag di stagione segue il calendario
  dell'Overworld, anche con i tick casuali; sotto il Greenhouse Glass cresce sempre, la verruca
  del Nether (di tutto l'anno) e il chorus (senza tag) come prima. Dalla 1.1.2.
- **Piante senza farina d'ossa.** Quelle nel tag `farmers_exchange:no_bone_meal`, che riempie
  il pack, crescono solo da sole (dalla 1.1.3).
- **Tooltip.** Sotto il nome di ogni oggetto vendibile una riga: prezzo al pezzo (un
  numero intero con l'icona della moneta), "di stagione" o "fuori stagione" (o l'età del
  vino), calo del mercato. Con Shift al massimo tre righe: prezzo pieno e quando il
  mercato si riprende, quanto rende lo stack in mano, il mercato condiviso.
- **Mercato di Farming for Blockheads.** Le offerte pagate in monete si pagano a valore:
  qualunque moneta va bene, il resto torna in monete, e se in tasca non basta paga la
  banca di Numismatics (si spegne dalla config). Con Shift+clic il primo acquisto usa tutto
  questo, le ripetizioni solo le monete messe nel riquadro. Tutti i controlli sono sul server.
  Dal cestino si prende sempre la pila intera; le monete nel riquadro tornano a chi esce o muore.
- **Licenze.** Gli articoli legati a una licenza hanno un lucchetto e non si comprano senza.
  Una licenza può essere a sua volta un articolo: comprata si attiva e sparisce, avuta in
  altro modo si attiva con il tasto destro.
- **Cassa di Selling Bin.** Sulla freccia una riga sola, "Stored: 452".
- **Vino che invecchia.** Con [Let's Do] Vinery il prezzo di un vino sale con i suoi anni,
  fino a un tetto deciso dal pack; il tooltip dice l'età e il prezzo del prossimo anno.
- **API per KubeJS e per altre mod**: stagione, prezzi, saturazione, vendite fatte dagli
  script.

## Requisiti

| Mod | Versione | |
|---|---|---|
| Minecraft | 1.21.1 | obbligatoria |
| NeoForge | 21.1.265 o più nuova | obbligatoria |
| [Serene Seasons](https://modrinth.com/mod/serene-seasons) | 10.1 o più nuova | obbligatoria: senza, il gioco non parte e lo dice |
| [wd's Selling Bin](https://modrinth.com/mod/wds-selling-bin) | 1.6 o più nuova | facoltativa: prezzi e saturazione |
| [Farming for Blockheads](https://modrinth.com/mod/farming-for-blockheads) | 21.1 o più nuova | facoltativa: mercato pagato a valore, licenze |
| [KubeJS](https://modrinth.com/mod/kubejs) | 2101 o più nuova | facoltativa: l'API negli script come `FarmersExchange` |
| [[Let's Do] Vinery](https://modrinth.com/mod/lets-do-vinery) | 1.5 o più nuova | facoltativa: prezzo del vino con l'età |
| [Create: Numismatics](https://modrinth.com/mod/numismatics) | 1.1 o più nuova | facoltativa: icone delle monete nei prezzi, la banca paga al mercato |

Con [Inventory Essentials](https://modrinth.com/mod/inventory-essentials) la mod ferma il Ctrl+clic
sugli slot che non riprendono l'oggetto (monete della banca, cestino del mercato, risultati).

Provata con Serene Seasons 10.1.0.9, wd's Selling Bin 1.6, Farming for Blockheads
21.1.14, KubeJS 2101.7.2, Vinery 1.5.6, Numismatics 1.1.0.

Va installata sul server; sui client è consigliata. Il server decide prezzi e acquisti;
il client mostra tooltip e lucchetti. Un client senza la mod entra lo stesso in un server
che ce l'ha (provato): vende e compra con le stesse regole, solo non vede prezzi nei
tooltip né lucchetti.

## Come scende e risale il prezzo

Per ogni prodotto il server conta il volume venduto di recente. Il prezzo di un pezzo è
il prezzo base per un moltiplicatore:

```
moltiplicatore = min + (1 - min) / (1 + volume / threshold)
```

Con i valori di default (`threshold` 256, `min` 0,5): mercato vuoto 100%; dopo 256 pezzi
75%; dopo 768 pezzi 62,5%; mai sotto 50%. Ogni giorno di gioco il volume perde il 25%
(`recovery_per_day`): dopo un giorno senza vendite 768 pezzi diventano 576, dopo tre
324. Conta l'ora del giorno dell'overworld, come per le stagioni: dormire fa passare il
tempo anche al mercato.

Il prezzo base è quello di Selling Bin (data map `selling_bin:selling_bin_value`, con i
suoi processor). I decimali non si perdono: si riportano da un pezzo all'altro.

Prodotti con lo stesso `group` dividono un solo mercato (per esempio due pomodori di mod
diverse): alternarli non aggira la saturazione.

## Dati (datapack)

Tre data map sugli oggetti, in `data/farmers_exchange/data_maps/item/<nome>.json` di
qualunque datapack (anche generate da KubeJS). Le chiavi sono oggetti o tag (`#c:crops`).
Vengono mandate ai client che hanno la mod.

### `saturation`: parametri del mercato

```json
{
  "values": {
    "#c:crops": { "min": 0.4 },
    "minecraft:wheat": { "threshold": 384, "recovery_per_day": 0.25 },
    "farmersdelight:tomato": { "group": "pomodori" },
    "farm_and_charm:tomato": { "group": "pomodori" },
    "minecraft:carrot": { "group": "carote" },
    "farmersdelight:carrot_crate": { "group": "carote", "units": 9 }
  }
}
```

| Campo | Significato | Se manca |
|---|---|---|
| `threshold` | pezzi venduti a cui il prezzo ha perso metà di quanto può perdere | config `defaults.threshold` (256) |
| `min` | moltiplicatore minimo, da 0 a 1 | config `defaults.min` (0,5) |
| `recovery_per_day` | quota del volume che sparisce ogni giorno, da 0 a 1 | config `defaults.recovery_per_day` (0,25) |
| `group` | i prodotti con lo stesso gruppo dividono il mercato | un mercato per oggetto |
| `group_name` | nome del mercato condiviso nel tooltip e nei comandi (testo o componente); basta su una voce | l'id del gruppo scritto per esteso |
| `units` | quanti pezzi del suo mercato vale un oggetto (una cassa: 9 carote), intero da 1 in su | 1 |

Le voci si uniscono campo per campo: un campo scritto per l'oggetto vince sullo stesso
campo arrivato da un tag, ovunque stiano nei file. Nell'esempio il grano ha soglia 384 e
minimo 0,4. Il moltiplicatore non scende mai sotto `global_min_multiplier` della config.

**Blocchi e casse (`units`, dalla 1.1.0).** Vendere un oggetto con `units: 9` pesa sul
mercato come 9 pezzi e paga come 9 pezzi venduti uno dopo l'altro al suo prezzo base diviso
9: con il valore in Selling Bin pari a 9 carote, una cassa rende esattamente quanto 9 carote
vendute insieme, e dopo la cassa la carota vale quanto dopo 9 carote. Il blocco va messo nel
`group` del prodotto: senza, avrebbe un mercato suo (la mod lo accetta e lo scrive nel log).
Il blocco ha bisogno anche della sua voce in `seasons`, uguale a quella del prodotto.

**Voci sbagliate.** NeoForge legge ogni file di data map tutto insieme: una voce sbagliata
(`units` 1.5, `min` 2, una stagione che non esiste) fa scartare **l'intero file di quel
datapack**, con l'errore "Could not read data map of type ..." nel log. Vale per tutte le data
map della mod.

### `seasons`: quando cresce un prodotto

```json
{ "values": { "minecraft:wheat": { "seasons": ["summer", "autumn"], "out_of_season_multiplier": 2 } } }
```

Serve a "di stagione / fuori stagione" nel tooltip e in `/exchange market <oggetto>`.
Stagioni: `spring`, `summer`, `autumn`, `winter` (anche in maiuscolo).

Fuori stagione il prezzo base si moltiplica per `out_of_season_multiplier` (facoltativo,
sopra 0 e al massimo 100); senza, vale `season.out_of_season_multiplier` della config. La
mod lo applica quando il prezzo serve (cassa, tooltip, comandi, API), prima di età e
saturazione: il nuovo prezzo vale appena cambia la stagione, senza `/reload`. Con prezzi
interi in monete, `out_of_season_multiplier` = prezzo fuori stagione / prezzo di stagione dà
esattamente quei numeri (16 → 25: 1.5625).

### `market_license`: licenze sul mercato di Farming for Blockheads

```json
{
  "values": {
    "bountifulfares:lemon_sapling": { "stage": "license_farmer", "name": "Farmer" },
    "#c:ingots/brass": { "stage": "license_mechanized", "name": { "translate": "mypack.license.mechanized", "color": "gold" } }
  }
}
```

- `stage`: il tag del giocatore che dà la licenza. Gli stage di KubeJS (e di FTB Quests
  tramite KubeJS) sono tag del giocatore; per le prove basta
  `/tag <giocatore> add license_farmer`.
- `name` (facoltativo): testo o componente di testo. Senza, il nome viene dalla chiave di
  traduzione `farmers_exchange.license.<stage>` o, se manca, dallo stage stesso.

La licenza segue l'oggetto: vale per ogni offerta del mercato che lo vende. Senza licenza
l'offerta si vede, si seleziona e mostra il prezzo, ma l'articolo resta nel cestino.
Se la licenza arriva con il mercato aperto, il lucchetto sparisce entro un secondo.

### `license_grant`: oggetti che sono licenze

```json
{
  "values": {
    "mypack:license_farmer": { "stage": "license_farmer" },
    "mypack:license_mechanized": { "stage": "license_mechanized", "requires": "license_farmer" }
  }
}
```

Gli oggetti li registra il pack (per esempio con KubeJS, ognuno con la sua icona); la mod
dice solo cosa danno.
- Comprato al mercato di Farming for Blockheads: lo stage arriva subito e l'oggetto sparisce
  (dal cursore, dalla tasca o da terra). Con KubeJS lo stage passa da `Stages.add`, quindi
  scattano gli eventi degli stage (FTB Quests se ne accorge); senza, è un tag semplice.
- Arrivato in un altro modo (premio di una quest): tasto destro per attivarlo.
- Chi ha già lo stage vede l'offerta con il lucchetto e "Already owned"; chi non ha lo
  stage di `requires` la vede con "Requires the license: …". Il server rifiuta in tutti e due
  i casi, anche con il tasto destro.

### `no_bone_meal`: piante che rifiutano la farina d'ossa

Un tag di blocchi, non una data map: `data/farmers_exchange/tags/block/no_bone_meal.json`. Nella
mod è vuoto.

```json
{ "values": [{ "id": "herbalbrews:coffee_plant", "required": false }] }
```

Sulle piante del tag la farina d'ossa non funziona e non si consuma, in ogni stagione: a mano,
dai distributori, dal deployer. Vale anche per Compost di Farm & Charm, terra fertilizzata col
forcone, annaffiatoio di Meadow e irrigatore di Slice & Dice. La crescita naturale e i terreni
che concimano da soli (Fertilized Farmland, Rich Soil) non cambiano. All'avvio il log dice
quanti blocchi ci sono: "Bone meal: refused by 5 blocks".

### `aging`: prezzo con l'età (vino di Vinery)

```json
{ "values": { "#vinery:red_wine": { "source": "vinery", "multipliers": [1.0, 1.667, 1.833, 2.0, 2.167, 2.333] } } }
```

- `multipliers`: moltiplicatore del prezzo base a 0, 1, 2... anni interi (gli anni del
  tooltip di Vinery, "Age"); l'ultimo vale per tutti gli anni dopo. Da 1 a 100 valori,
  ognuno maggiore di 0. Il prezzo base resta quello di Selling Bin: è il prezzo del vino
  giovane.
- `source` (facoltativo, default `vinery`): la mod che sa l'età. Per ora solo Vinery.
- Se l'età non si può leggere (Vinery assente o cambiata, vino mai fermentato) vale il
  prezzo base.
- L'età moltiplica il prezzo prima della saturazione; il mercato del prodotto resta uno.

Vinery si legge per riflessione (`WineYears.hasWineYear`, `WineYears.getWineAgeYears` e,
per il tooltip, la config). Con Vinery 1.5.6 e la config di default il vino invecchia
ovunque, anche in una cassa normale, e 1,5 volte più in fretta nei suoi depositi
(portabottiglie, cassetta, scaffali, bottiglia posata) senza luce del cielo. Il tooltip
legge queste impostazioni dalla config di Vinery.

Un esempio completo, le righe di KubeJS con cui un pack genera queste data map, è in
[docs/KUBEJS.md](docs/KUBEJS.md).

## Config

Config del server: `config/farmers_exchange-server.toml`; una copia nella cartella
`serverconfig/` di un mondo vale solo per quel mondo. In singleplayer si cambia anche dal
gioco: Mods → Farmers' Exchange → Config.

| Voce | Default | |
|---|---|---|
| `season.check_interval_ticks` | 20 | ogni quanto si legge la stagione |
| `season.out_of_season_multiplier` | 1.5 | prezzo fuori stagione dei prodotti senza un moltiplicatore loro |
| `saturation.enabled` | true | spenta: tutto si vende a prezzo base |
| `saturation.global_min_multiplier` | 0.25 | pavimento per tutti i prodotti |
| `saturation.recovery_interval_ticks` | 1000 | ogni quanto i mercati recuperano (il recupero di un giorno non cambia) |
| `saturation.sync_interval_ticks` | 100 | tempo minimo tra due aggiornamenti dei prezzi ai giocatori |
| `saturation.defaults.threshold` / `min` / `recovery_per_day` | 256 / 0.5 / 0.25 | valori per i prodotti senza voce nella data map |
| `market.pay_from_bank` | true | nel mercato di FFB, se le monete non bastano paga la banca di Numismatics |
| `season.out_of_season_growth_guard` | true | con Serene Seasons su "Can't grow", niente crescita fuori stagione da macchine e altre mod; spenta: come Serene Seasons da solo |

Config del client, `config/farmers_exchange-client.toml`: `tooltip.mode` = `ALWAYS` (riga
sempre, dettagli con Shift) oppure `SHIFT` (tutto solo con Shift).

## Comandi

| Comando | Chi | |
|---|---|---|
| `/exchange market` | tutti | i mercati saturi, con la percentuale e il tempo per tornare al 95% |
| `/exchange market <oggetto>` | tutti | prezzo base, mercato, prezzo attuale, quanto rende uno stack, stagione, recupero |
| `/exchange market reset <oggetto>` / `reset all` | operatori | riporta a prezzo pieno |
| `/exchange season` | operatori | stagione, giorno e giorni al cambio |

## API per KubeJS

In ogni script esiste `FarmersExchange`, senza `Java.loadClass` (la mod porta un file
`kubejs.bindings.txt`). Gli oggetti si possono passare come testo (`'16x minecraft:wheat'`).

```js
FarmersExchange.isSeasonKnown()                              // false nei menu, prima del mondo
FarmersExchange.getSeasonName()                              // 'SPRING', 'SUMMER', 'AUTUMN', 'WINTER'
FarmersExchange.getSubSeason()                               // EARLY_SPRING ... LATE_WINTER
FarmersExchange.getProductSeasons('minecraft:wheat')         // dalla data map seasons
FarmersExchange.isInSeason('minecraft:wheat')
FarmersExchange.getSeasonMultiplier('minecraft:wheat')       // 1 di stagione, altrimenti quello fuori stagione
FarmersExchange.isSaturationEnabled()
FarmersExchange.getBasePrice('minecraft:wheat')              // un pezzo, senza saturazione (con stagione ed età)
FarmersExchange.getSaturationMultiplier('minecraft:wheat')   // 1 = prezzo pieno
FarmersExchange.getAgeYears(stack)                           // anni interi di un vino, -1 se non si sa
FarmersExchange.getAgeMultiplier(stack)                      // quanto l'età moltiplica il prezzo base
FarmersExchange.getUnitSellPrice('minecraft:wheat')          // il prossimo pezzo (un blocco con units: i suoi pezzi venduti insieme)
FarmersExchange.getSellPrice('64x minecraft:wheat')          // tutto lo stack, pezzo per pezzo
FarmersExchange.recordSale('16x minecraft:wheat')            // vendita fatta da uno script: registra e dice quanto paga
FarmersExchange.recordSale('16x minecraft:wheat', 30)        // lo stesso, con un prezzo base scelto dallo script
```

- I prezzi sono nelle unità di Selling Bin (le stesse della sua data map).
- `recordSale` registra la vendita sul mercato e restituisce quanto paga; togliere gli
  oggetti e dare le monete lo fa lo script. Solo negli script server.
- Sul server le risposte sono lo stato vero del mercato; sul client sono quello che il
  server ha mandato (al massimo qualche secondo indietro).

Cambio di stagione, da uno startup script (è un evento di NeoForge, sul thread del server):

```js
NativeEvents.onEvent(Java.loadClass('it.g4l1le07.farmersexchange.api.event.FarmSeasonChangedEvent'), e => {
  if (e.isSeasonChange()) console.info(`Stagione: ${e.getOldSeason()} -> ${e.getNewSeason()}`)
})
```

Da Java: `it.g4l1le07.farmersexchange.api.FarmersExchangeAPI` (stessi metodi) e l'evento
`FarmSeasonChangedEvent` su `NeoForge.EVENT_BUS`.

## Agganci ad altre mod

La mod usa ventidue mixin, ognuno su un solo punto. Undici riguardano soldi e merce:

- wd's Selling Bin, `SellingBinBlockEntity.sell`: la scrittura del valore incassato,
  per applicare stagione e saturazione pezzo per pezzo;
- wd's Selling Bin, `Currency.getListOfCurrenciesFromValue`: il tooltip della freccia
  della cassa, una riga sola (solo grafica);
- Farming for Blockheads, `MarketMenu.isReadyToBuy`: il controllo che sta dietro ogni
  modo di prendere l'articolo dal cestino, per licenze e pagamento a valore;
- Farming for Blockheads, `MarketMenu.onItemBought`: dove il mercato prende il
  pagamento, per prenderlo a valore e dare il resto;
- Farming for Blockheads, `MarketMenu.clicked`: segna solo dove inizia e finisce un clic,
  perché uno Shift+clic non spenda tutti i soldi del giocatore;
- Farming for Blockheads, `FarmingForBlockheads.getDefaultPaymentComponent`: il testo
  del prezzo delle offerte (solo grafica);
- Farming for Blockheads, `MarketBasketSlot.remove` (aggiunto) e `MarketMenu.quickMoveStack`:
  dal cestino esce la pila intera o niente;
- wd's Selling Bin, `SellingBinBlock.useItemOn`: segna la cassa come cambiata dopo un clic;
- Inventory Essentials, `ServerInventoryTransfers.singleTransfer`: il Ctrl+clic, rifiutato dagli
  slot che non riprendono l'oggetto;
- Create: Numismatics, `BankMenu.quickMoveStack`: lo Shift+clic toglie dal conto solo le monete
  mosse davvero.

Sette avvolgono la chiamata a `BonemealableBlock.performBonemeal` delle mod che fanno
crescere le colture da sole; fuori stagione la chiamata salta (stessa regola di Serene
Seasons, solo con `out_of_season_crop_behavior = 1`):

- Farm & Charm: `FertilizerItem.useOn` (Fertilizer), `FertilizedFarmlandBlock.applyBonemealEffect`
  (Fertilized Farmland), la lambda di `FertilizedSoilBlock.applyBoneMealEffect` (Fertilized
  Soil col forcone);
- Meadow: `WateringCanItem.useOnFertilizable` (annaffiatoio su una coltura) e
  `useOnGround` (sott'acqua, come la farina d'ossa);
- Farmer's Delight: `RichSoilBlock.boostPlant` (Rich Soil e Rich Soil Farmland);
- Slice & Dice: la lambda di `FertilizerAction.Type.consume` (irrigatore con concime liquido).

Dispenser e deployer di Create non hanno mixin: usano la farina d'ossa normale, che passa
dall'evento `BonemealEvent` di NeoForge, rifiutato fuori stagione. All'avvio del server il
log dice quanti agganci sono attivi, ad esempio "Out-of-season growth guard: 9/9 hooks
active"; quelli delle mod non installate non contano come errore.

Gli altri due agganci di quei nove non passano dalla farina d'ossa: la lambda di
`ScarecrowBlockEntity.tick` (spaventapasseri di Farm & Charm) e `Bee.BeeGrowCropGoal.tick` di
Minecraft (le api). Un altro mixin su `FertilizerItem.useOn` toglie dalle piante scelte dal
Compost quelle del tag `no_bone_meal`.

L'ultimo è su Minecraft: `BlockStateBase.randomTick`, il tick casuale di
ogni blocco (dalla 1.1.2). Fuori dall'Overworld, nelle dimensioni senza stagioni, salta il tick
di una coltura con tag di stagione che non è di stagione nel calendario dell'Overworld; nel
resto del mondo non fa niente, ci pensa Serene Seasons. Il log lo dice all'avvio: "Seasons
outside the Overworld: follow the Overworld calendar".

Prima di applicarli la mod controlla che quel punto sia come se lo aspetta. Se una
versione nuova di quelle mod lo cambia, il mixin resta fuori e il gioco parte: errore o
avviso chiaro nel log. Nel frattempo gli oggetti si vendono al prezzo base, gli articoli
con licenza si comprano anche senza, le offerte in monete tornano alla regola di FFB
(le monete esatte nel riquadro del pagamento) e i testi tornano quelli originali.

La riga di prezzo che Selling Bin mette nei tooltip viene tolta (mostrava il prezzo senza
saturazione); al suo posto c'è quella di Farmers' Exchange.

Vinery non ha mixin: la mod cerca i suoi metodi per nome all'avvio. Se non li trova scrive
nel log quale manca e i vini restano al prezzo base. Con questa mod non usare il pack
integrato "Selling Bin - Vinery Wine": il suo processore dell'età cerca una classe che
Vinery 1.5.6 ha spostato e va in errore vendendo il vino.

## Costruire la mod

Serve Java 21. Un comando:

```bash
./gradlew build
```

Compila, esegue i test JUnit e produce `build/libs/farmers_exchange-neoforge-1.21.1-1.1.3.jar`.
La build è riproducibile: con gli stessi sorgenti il jar è identico byte per byte. Le
versioni delle altre mod sono fissate in `gradle.properties` (Maven di Modrinth).

Prove in gioco automatiche (server dedicato di sviluppo, Serene Seasons, Selling Bin e
Farming for Blockheads veri):

```bash
./gradlew runGameTestServer
```

Varianti: `-Pwith_optional_mods=false` (senza Selling Bin, Farming for Blockheads e Vinery),
`-Pwith_vinery=false`, `-Pwith_serene_seasons=false` (il server non deve partire),
`-Ppack_mods_dir=<cartella mods>` (aggiunge da un'istanza Inventory Essentials, Create, Numismatics,
Farm & Charm, Meadow, Farmer's Delight e Slice & Dice, che la build non scarica). Come è provata la mod:
[docs/TEST.md](docs/TEST.md).

Server e client di sviluppo, anche insieme:

```bash
./gradlew runServer
```

```bash
./gradlew runClient -Pjoin=localhost:25565
```

Il server usa la cartella `runs/server` (per avviarlo va accettata l'EULA di Minecraft in
`runs/server/eula.txt`); il client usa `run/` ed entra subito nel server indicato con
`-Pjoin`. Le stesse varianti `-Pwith_...` valgono anche qui.

Un client con le altre mod ma **senza** Farmers' Exchange, per provare che entra in un server
con la mod:

```bash
./gradlew runClientWithoutMod -Pjoin=localhost:25565
```

## Documenti

- [CHANGELOG.md](CHANGELOG.md): cosa cambia a ogni versione.
- [docs/KUBEJS.md](docs/KUBEJS.md): le righe di KubeJS del pack per cui è nata la mod.
- [docs/ISSUE-FFB.md](docs/ISSUE-FFB.md): domanda all'autore di Farming for Blockheads (inviata, issue #267).
- [docs/RILASCIO.md](docs/RILASCIO.md): checklist di rilascio; [docs/TEST.md](docs/TEST.md): prove.
- [docs/PAGINA.md](docs/PAGINA.md), [docs/MODRINTH.md](docs/MODRINTH.md): descrizioni della mod (non usate su Modrinth, vedi RILASCIO).
- [docs/RICERCA.md](docs/RICERCA.md), [docs/PIANO.md](docs/PIANO.md),
  [docs/DIARIO.md](docs/DIARIO.md): ricerca, piano e diario dello sviluppo.

## Licenza

[MIT](LICENSE). Si può includere nei modpack, modificare e ridistribuire, citando
l'autore. Le altre mod restano dei loro autori e con le loro licenze: Farmers' Exchange non ne
contiene il codice. Farming for Blockheads è "All Rights Reserved" e la sua pagina dei
permessi non parla di mixin: Farmers' Exchange ne cambia sei metodi mentre il gioco gira,
senza ridistribuirlo. Prima di pubblicare si chiede all'autore.

Autore: G4l1le07.
