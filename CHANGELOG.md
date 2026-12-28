# Changelog

## 1.1.3 - 28 dic 2026 (Beta, non pubblicata)

Correzioni dalla caccia ai bug del pack. Tra parentesi il numero del bug.

**Soldi e merce**
- Ctrl+clic di Inventory Essentials (1-03, 4-01): sul server il trasferimento di un pezzo è
  rifiutato dagli slot in cui l'oggetto non si può rimettere. Prima creava fino a 63 monete a
  clic nel Bank Terminal di Numismatics e dava 15 pezzi gratis dal cestino del Market. Per la
  stessa regola non fa più niente sul risultato di crafting, fornaci e villager.
- Bank Terminal (1-04): lo Shift+clic toglie dal conto solo le monete entrate nell'inventario.
- Market di Farming for Blockheads (4-02): le monete nel riquadro tornano a chi esce, muore o
  gioca quando il server si ferma. A inventario pieno cadono a terra.
- Market (4-03): clic destro e tasto Q prendono la pila intera, che è quella pagata; lo
  Shift+clic non compra se la pila non entra tutta.
- Selling Bin (4-05): i pezzi aggiunti col clic destro a una pila già dentro si salvano.

**Colture**
- Spaventapasseri di Farm & Charm e api (5-02, 5-07): fuori stagione non fanno crescere le
  colture. In stagione e sotto la serra sì. Gli agganci della guardia sono nove.
- Tag di blocchi `farmers_exchange:no_bone_meal` (1-06), vuoto nella mod: le piante che ci
  stanno rifiutano la farina d'ossa senza consumarla, a mano, dai distributori e dalle
  macchine. Le saltano anche Compost e terra fertilizzata di Farm & Charm, annaffiatoio di
  Meadow e irrigatore di Slice & Dice.

**Tooltip**
- Collegati a un server, nel Nether e nell'End i prezzi seguono la stagione dell'Overworld
  (4-06). Serve la 1.1.3 sul server e sul client.

**Prove**
- JUnit 145/145. GameTest 97/97 con i jar del pack (proprietà nuova `pack_mods_dir`), 95/95
  con le facoltative di sviluppo, 92/92 senza Vinery, 57/57 senza facoltative.
- Il jar parte su un server dedicato con e senza le mod facoltative. Non provata in gioco.

## 1.1.2 - 18 dic 2026 (Beta, non pubblicata)

**Stagioni anche fuori dall'Overworld**
- Serene Seasons ha le stagioni solo nelle dimensioni di `whitelisted_dimensions` (di default
  l'Overworld): altrove considera fertile ogni coltura, tutto l'anno. Quindi nel Nether e
  nell'End le colture crescevano sempre, anche con farina d'ossa, dispenser e macchine, perché
  la protezione della mod usa la stessa regola.
- Ora, con la protezione accesa e `out_of_season_crop_behavior = 1`, fuori dall'Overworld
  (in una dimensione senza stagioni) una coltura con un tag di stagione cresce solo se è di
  stagione secondo il calendario dell'Overworld, oppure sotto il Greenhouse Glass. Vale per i
  tick casuali (mixin nuovo `SeasonalRandomTickMixin`, su Minecraft) e per tutta la protezione
  già esistente (farina d'ossa, dispenser, deployer, agganci alle altre mod).
- Le colture di tutto l'anno (la verruca del Nether, nei tag di default) e le piante senza
  tag (il chorus) crescono come prima. Le dimensioni con stagioni proprie restano a Serene
  Seasons.
- Log all'avvio: "Seasons outside the Overworld: follow the Overworld calendar", oppure "not
  enforced" quando la protezione non è attiva.

**Prove**
- GameTest nuovi `OtherDimensionGrowthGameTests` (7): Nether in stagione cresce con i tick
  casuali, fuori stagione no (tick casuali e farina d'ossa), sotto vetro sì, verruca invariata;
  End fuori stagione no, in stagione sì.
- JUnit 143/143; GameTest 72/72 con tutte le mod, 69/69 senza Vinery, 43/43 senza le
  facoltative. Non provata in concept-dev.

## 1.1.0 - 9 dic 2026 (Beta)

**Blocchi e casse che valgono più pezzi**
- Campo nuovo `units` nella data map `farmers_exchange:saturation`: quanti pezzi del suo
  mercato vale un oggetto (una cassa di carote: 9, un melone: 5 fette), intero da 1 in su,
  1 se manca. Vendere N oggetti con `units: U` pesa sul mercato come N x U pezzi e paga come
  quei pezzi venduti uno dopo l'altro al prezzo base dell'oggetto diviso U: una cassa rende
  esattamente quanto 9 carote vendute insieme, e dopo la cassa la carota vale quanto dopo 9
  carote.
- Lo stesso conto nel tooltip, in `/exchange market` (riga nuova "Each one counts as 9 pieces
  on the market") e nell'API: `getUnitSellPrice`, `getSellPrice`, `recordSale`.
  `getSaturationMultiplier` resta lo stato del mercato, uguale per tutti gli oggetti del
  gruppo.
- Avviso nel log per una voce con `units` sopra 1 e senza `group` (avrebbe un mercato suo).
  Un valore sbagliato (0, negativo, con la virgola, testo) è un errore: come per gli altri
  campi, NeoForge scarta l'intero file della data map di quel datapack.
- Le voci senza `units` funzionano come nella 1.0.0.

**Documenti**
- README e `KUBEJS.md` con il campo `units`, la nota corretta sulle voci sbagliate (si perde
  il file intero, non la sola voce) e il nome del pack, Cropolis. README: "Developed with AI
  assistance."

**Distribuzione**
- Prima versione pubblicata, come release di GitHub (`v1.1.0`, jar allegato): la mod non va
  su Modrinth, le cui regole (sezione 6) non ammettono progetti fatti in prevalenza con l'AI.

## 1.0.0 - 25 nov 2026 (Beta)

Prima versione pubblica di Farmers' Exchange, per Minecraft 1.21.1 e NeoForge 21.1.265 o
più nuova. Durante lo sviluppo la mod si chiamava FarmSim Core (id `farmsim_core`, comando
`/farmsim`): non è mai stata pubblicata con quel nome.

**Mercato**
- Saturazione sul Selling Bin di wd's Selling Bin: il prezzo scende pezzo per pezzo vendendo
  tanto dello stesso prodotto e risale ogni giorno di gioco. Un mercato per mondo, salvato
  con il mondo. Vale per "vendi uno", "vendi tutto" e auto-vendita.
- Parametri per oggetto o per tag nella data map `farmers_exchange:saturation`: soglia,
  minimo, recupero, gruppi di prodotti che dividono il mercato e il loro nome
  (`group_name`). Valori di riserva e pavimento globale nella config del server.

**Stagioni** (Serene Seasons, obbligatoria)
- Data map `farmers_exchange:seasons`: stagioni di ogni prodotto e
  `out_of_season_multiplier`. Fuori stagione il prezzo sale, dal momento in cui cambia la
  stagione, senza `/reload`. Riserva nella config: `season.out_of_season_multiplier` (1,5).
- Con Serene Seasons su `out_of_season_crop_behavior = 1` ("Can't grow") una coltura fuori
  stagione non cresce nemmeno con la farina d'ossa di macchine e altre mod: dispenser,
  deployer di Create, Fertilizer, Fertilized Farmland e Fertilized Soil di Farm & Charm,
  Watering Can di Meadow, Rich Soil e Rich Soil Farmland di Farmer's Delight, irrigatore di
  Slice & Dice con concime liquido. La regola è quella di Serene Seasons (tag dei blocchi,
  biomi, Greenhouse Glass): le colture di stagione, sotto serra o senza tag crescono come
  prima. Config `season.out_of_season_growth_guard` (accesa); all'avvio il log dice quanti
  agganci sono attivi ("Out-of-season growth guard: 7/7 hooks active").

**Vino** ([Let's Do] Vinery, facoltativa)
- Data map `farmers_exchange:aging`: un moltiplicatore del prezzo per ogni anno intero,
  l'ultimo vale per sempre. L'età si legge da Vinery per riflessione: se una sua versione
  sposta i metodi il gioco parte, il log lo dice e i vini si vendono al prezzo base.

**Tooltip**
- Una riga sempre: prezzo al pezzo (numero intero, con l'icona della moneta di Numismatics),
  stagione o età del vino, calo del mercato. Con Shift al massimo tre righe: prezzo pieno e
  recupero, quanto rende la pila, mercato condiviso. Config del client `tooltip.mode`.
- Tolte la riga di prezzo di Selling Bin (senza saturazione) e la riga "Age" di Vinery
  (l'età è nella nostra). Cassa di Selling Bin: sulla freccia una riga sola, "Stored: 452".

**Mercato di Farming for Blockheads** (facoltativo)
- Le offerte in monete si pagano a valore: qualunque moneta, dal riquadro del pagamento, poi
  dalla tasca, poi dalla banca di Numismatics (`market.pay_from_bank`); il resto torna in
  monete. Shift+clic: il primo acquisto usa tutto, le ripetizioni solo le monete nel
  riquadro. Il prezzo è scritto come valore. Le offerte non in monete restano come sono.
- Licenze: data map `farmers_exchange:market_license` (lucchetto sulle offerte, acquisto
  rifiutato dal server) e `farmers_exchange:license_grant` (oggetti che sono licenze:
  comprati danno lo stage e spariscono, avuti in altro modo si attivano con il tasto
  destro; "Already owned", "Requires the license"). Con KubeJS lo stage passa dai suoi
  stage, quindi FTB Quests se ne accorge.

**Per script e altre mod**
- Comandi `/exchange market [oggetto]`, `/exchange market reset`, `/exchange season`.
- API `FarmersExchangeAPI` per Java e `FarmersExchange` per KubeJS; evento
  `FarmSeasonChangedEvent`.

**Solidità**
- Tredici agganci ad altre mod (sei a Selling Bin e FFB, sette alle mod che fanno crescere
  le colture), controllati prima di applicarli: se una mod cambia, il gioco parte, quella
  funzione torna com'era in origine e il log lo dice.
- Funziona con e senza le mod facoltative; un client senza la mod entra in un server che ce
  l'ha. Build riproducibile (stesso jar byte per byte da `gradlew build`). Testi in inglese.
  Licenza MIT.

## Storia dello sviluppo

Le voci qui sotto usano i nomi di allora: FarmSim Core, `farmsim_core`, `/farmsim`,
`FarmSim`, `it.g4l1le07.farmsim`. Oggi sono Farmers' Exchange, `farmers_exchange`,
`/exchange`, `FarmersExchange`, `it.g4l1le07.farmersexchange`.

### Dalla 1.0.0 del 13 nov a quella pubblicata (versione sempre 1.0.0)
- 15 nov: prezzo del vino con l'età.
- 16-17 nov, dopo la prova in gioco: solo inglese, prezzi interi, tooltip rifatto, nome dei
  mercati condivisi, prezzo fuori stagione senza `/reload`, mercato pagato a valore con la
  banca, licenze come articoli, riga della cassa.
- 25 nov: nuovo nome. Code review: Shift+clic nel mercato non svuota più tasca e banca
  (ripete solo con le monete nel riquadro); il client non mostra più per un attimo
  l'inventario pieno; la banca di Numismatics si cerca all'avvio del server e non mentre le
  mod si caricano; un client su un server senza la mod non applica il prezzo fuori stagione.
- 4 dic: niente crescita fuori stagione con la farina d'ossa di macchine e altre mod.

### Fase 4 - licenze sul mercato di Farming for Blockheads (12 nov 2026, versione 0.4.0)
- Nuova data map `farmsim_core:market_license` (item o tag → `stage` e `name`): dice quale
  licenza serve per comprare un oggetto al mercato di Farming for Blockheads. La licenza
  è uno stage di KubeJS, cioè un tag del giocatore (va bene anche `/tag`).
- Senza licenza l'offerta si vede, si seleziona e mostra il prezzo, ma l'articolo resta
  nel cestino: nessun modo di prenderlo (clic, Shift+clic, tasti numerici, Q). Il blocco
  è sul server; il client fa lo stesso conto per non mostrare acquisti che il server
  annullerebbe, e il mercato mostra il suo segno "non acquistabile".
- Le offerte bloccate hanno un velo scuro e un lucchetto; il tooltip dice "Serve la
  licenza: Agricoltore". Se una licenza arriva o se ne va con il mercato aperto, i
  lucchetti si aggiornano entro un secondo.
- Se una versione futura di Farming for Blockheads cambia il punto agganciato, il gioco
  parte lo stesso: errore chiaro nel log all'avvio del server e avviso in `/farmsim market`
  (gli articoli con licenza restano comprabili da tutti finché la mod non si aggiorna).
- Senza Farming for Blockheads non cambia niente.
- `docs/KUBEJS.md`: righe per generare la data map da `FS_ARTICOLI_LICENZA` e per mettere
  gli articoli con licenza nel mercato, in una scheda "Con licenza".
- Test: 99 JUnit, 30 GameTest (20 senza le mod facoltative), con un vero menu del mercato;
  prova in concept-dev con il pack, mercato e clic veri.

### Fase 3 - prezzo nei tooltip (12 nov 2026, versione 0.3.0)
- Nel tooltip di ogni oggetto vendibile, subito sotto il nome, una riga con il prezzo
  attuale al pezzo, "di stagione" o "fuori stagione" e lo stato del mercato:
  "Vendita: 0,33 Spur al pezzo · fuori stagione · mercato saturo -12%" (giallo fino a
  -24%, rosso da -25%).
- Con Shift, i dettagli: prezzo pieno, quanto rende lo stack che hai in mano venduto
  pezzo per pezzo, stagioni in cui cresce, giorni per tornare al 95% (o al prezzo pieno),
  prodotti con cui divide il mercato.
- La riga di prezzo di wd's Selling Bin non compare più: mostrava il prezzo senza
  saturazione. Al suo posto c'è la nostra.
- Config client `tooltip.mode`: `ALWAYS` (riga sempre, dettagli con Shift, predefinito)
  oppure `SHIFT` (tutto solo con Shift). Si cambia anche dal gioco: Mods → FarmSim Core →
  Config.
- Nuova data map `farmsim_core:seasons` (item → stagioni in cui cresce). La data map
  `saturation` e quella delle stagioni arrivano ora anche ai giocatori: il client calcola
  da sé prezzo dello stack e giorni al recupero.
- `/farmsim market <item>` dice se il prodotto è di stagione ("fuori stagione, cresce in
  Estate, Autunno").
- API: `getProductSeasons`, `isInSeason`; sul client `getSellPrice` è ora pezzo per pezzo.
  Un client con la mod su un server senza la mod non vede saturazione.
- `docs/KUBEJS.md`: righe anche per generare le stagioni dalla tabella del pack.
- Test: 91 JUnit (nuovo controllo automatico che nessuna classe comune nomini classi solo
  client, Selling Bin o Serene Seasons), 24 GameTest (19 senza Selling Bin).

### Fase 2 - saturazione del mercato (12 nov 2026, versione 0.2.0)
- Vendere tanto dello stesso prodotto ne abbassa il prezzo, pezzo per pezzo: dentro uno
  stack venduto in un colpo il prezzo cala già. Vale per tutte le vie di vendita del
  Selling Bin: "vendi uno", "vendi tutto", auto-vendita (anche alimentata da una tramoggia).
  Ogni pezzo venduto viene registrato una volta sola; tooltip, JEI, slot e tramogge non
  registrano niente.
- Curva: `min + (1 - min) / (1 + volume / threshold)`. Recupero: ogni giorno di gioco
  sparisce il 25% del volume (configurabile); conta l'ora del giorno dell'overworld, come
  per le stagioni (dormire conta, il tempo fermo ferma anche il mercato).
- Un mercato unico per mondo, condiviso da tutti i giocatori, salvato in
  `data/farmsim_core_market.dat`.
- Parametri nella data map `farmsim_core:saturation` (`threshold`, `min`,
  `recovery_per_day`, `group`), per item o per tag; le voci si uniscono campo per campo
  (l'item vince sul tag); i campi mancanti vengono dalla config. I prodotti con lo stesso
  `group` dividono un solo mercato.
- Config server `saturation`: attiva sì/no, moltiplicatore minimo globale, intervallo del
  recupero, intervallo minimo tra due aggiornamenti ai giocatori, valori di riserva.
- Ai giocatori arrivano solo i moltiplicatori dei prodotti sotto il 99,5%, al massimo
  ogni 5 secondi; l'elenco completo all'ingresso e dopo `/reload`. Chi entra senza la mod
  può giocare lo stesso.
- Comandi: `/farmsim market` (prodotti saturi), `/farmsim market <item>` (prezzo base,
  stagione, saturazione, prezzo attuale, quanto rende uno stack adesso, giorni al 95% e al
  100%), per tutti; `/farmsim market reset <item>|all` per gli operatori. I numeri seguono
  la lingua del giocatore.
- API: `isSaturationEnabled`, `getSaturationMultiplier`, `getUnitSellPrice`,
  `getSellPrice` (sul server uguale al centesimo a una vendita vera), `recordSale` per le
  vendite fatte da script.
- Se una versione futura di Selling Bin cambia il metodo di vendita, la mod non lo tocca:
  errore chiaro nel log, avviso nel comando, oggetti venduti al prezzo base, nessun crash.
- `docs/KUBEJS.md`: le righe da aggiungere al pack per avere i parametri per fascia
  (base 384, ortaggi 256, frutta 192, premium 128 pezzi; minimo 50%; recupero 25%).
- Test: 77 test JUnit, 17 GameTest (12 senza Selling Bin).

### Fase 1 - nucleo (10 nov 2026, versione 0.1.0)
- Progetto ModDevGradle 2.0.148 per NeoForge 21.1.265, Java 21, mappature Parchment
  2024.11.17, Gradle Wrapper 9.5.1. `gradlew build` compila, esegue i test JUnit e
  produce `build/libs/farmsim_core-neoforge-1.21.1-0.1.0.jar`.
- Dipendenze: Serene Seasons obbligatoria; wd's Selling Bin, Farming for Blockheads
  e KubeJS facoltative. Senza Serene Seasons il gioco non parte e dice quale mod manca.
- `SeasonTracker`: legge la stagione dell'overworld da Serene Seasons ogni 20 tick
  (config `season.check_interval_ticks`) e lancia `FarmSeasonChangedEvent` sul bus
  NeoForge a ogni cambio di sottostagione, con stagione e sottostagione vecchie e nuove.
- Comando `/farmsim season` (operatori): stagione, sottostagione, giorno della
  stagione, giorni al prossimo cambio.
- `FarmSimAPI`: stagione attuale, prezzo base di un pezzo, prezzo di vendita di uno
  stack, moltiplicatore di saturazione (per ora sempre 1.0). Negli script KubeJS è
  disponibile come `FarmSim`.
- Prezzi base letti da wd's Selling Bin quando è installata; senza, i prezzi sono 0.
- Plugin dei mixin: i mixin di una mod facoltativa si applicano solo se la mod c'è.
  In questa fase non ci sono ancora mixin.
- Testi in italiano e in inglese.
- Test: 16 test JUnit, 3 GameTest su server dedicato di sviluppo.

### Fase 0 - ricerca e piano (10 nov 2026)
- `docs/RICERCA.md`: come funzionano Serene Seasons 10.1.0.9, wd's Selling Bin 1.6,
  Farming for Blockheads 21.1.14 e KubeJS 2101.7.2 nei punti che servono alla mod,
  verificato decompilando i jar di concept-dev; licenze delle mod.
- `docs/PIANO.md`: architettura, classi, formati dei dati, comandi, config, test e
  decisioni da approvare.
- Nessun codice.
