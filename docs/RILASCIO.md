# Rilascio di Farmers' Exchange

Checklist da ripetere a ogni versione. Accanto a ogni voce, l'esito per la 1.0.0 Beta
(25 nov 2026, dopo la rinomina e l'ultima code review). Chi pubblica: G4l1le07; controlli
tecnici fatti durante lo sviluppo.

## Prima del rilascio

- [x] **Versione** in `gradle.properties` (`mod_version=1.0.0`) e voce in `CHANGELOG.md`.
- [x] **Build pulita**: `./gradlew clean build` senza avvisi del compilatore; JUnit 130/130.
- [x] **Build riproducibile**: due `clean build --no-build-cache` di fila danno lo stesso jar,
  SHA-256 `ad125f47695d5e0ed344e4d4d6393e7852ab9efb4756267e60b928f3c0527d31`.
- [x] **Contenuto del jar** (`farmers_exchange-neoforge-1.21.1-1.0.0.jar`): solo classi della
  mod (tutte in `it/g4l1le07/farmersexchange`), `neoforge.mods.toml` (versione, licenza MIT,
  logo, dipendenze), mixin, lingua `en_us`, sprite del lucchetto, `kubejs.bindings.txt`,
  `LICENSE_farmers_exchange`. Niente test né datapack di prova, nessuna traccia del nome
  vecchio.
- [x] **GameTest** (server dedicato di sviluppo): 53/53 con tutte le mod, 25/25 senza le mod
  facoltative, 50/50 senza Vinery.
- [x] **Senza Serene Seasons**: il server non parte e dice "Mod farmers_exchange requires
  sereneseasons 10.1 or above. Currently, sereneseasons is not installed".
- [x] **Server dedicato vero** (`./gradlew runServer`, EULA accettata solo in
  `runs/server`): avvio, comandi `/exchange` via RCON, `/farmsim` sconosciuto, `/season set`,
  arresto pulito; con e senza le mod facoltative. Nessun errore della mod (gli avvisi sulle
  voci di età vengono dai dati di prova).
- [x] **Client su un server dedicato** (due processi, rete vera,
  `./gradlew runClient -Pjoin=localhost:25565`): ingresso e uscita puliti, con e senza le mod
  facoltative; scollegato pulito anche alla chiusura del server.
- [x] **Client senza la mod** sullo stesso server (`./gradlew runClientWithoutMod
  -Pjoin=localhost:25565`): entra e resta collegato, nessun avviso o errore sui due lati.
- [x] **Pack completo** (concept-dev, con KubeJS, copia del mondo, sostituzioni di
  `KUBEJS.md` applicate agli script): data map, prezzi, cassa, mercato, licenze, banca, cambio
  di stagione senza `/reload`, tooltip con e senza Shift, lista Mods con icona, versione,
  licenza e descrizione. Log: nessun avviso nuovo della mod; l'unica riga nuova dovuta alla
  rinomina è "farmsim_core (version 1.0.0 -> MISSING)" alla prima apertura di un mondo.
- [x] **Code review** delle modifiche della versione (esito in `CHANGELOG.md`, 25 nov).
- [x] **Documentazione**: `README.md`, `CHANGELOG.md`, `docs/PAGINA.md` con gli screen nuovi,
  `docs/KUBEJS.md`, `LICENSE`.

## Rilascio

- [x] Commit e tag `v1.0.0` nel repository (1.0.0 mai pubblicata). Dopo la riscrittura della
  storia del 10 dic 2026 il tag punta a `7d14ffc`.
- [ ] Un sì esplicito dall'autore di Farming for Blockheads per i mixin sul suo mercato
  (licenza "All Rights Reserved", vedi `docs/RICERCA.md` cap. 6). La domanda è pronta in
  `docs/ISSUE-FFB.md`, inviata il 28 nov 2026 (issue #267 di FFB). **Senza, non si pubblica.**
- **Dove:** release di GitHub, non Modrinth. Le regole di Modrinth (sezione 6) vietano di
  pubblicare progetti fatti in prevalenza con l'AI, e Farmers' Exchange lo è (decisione del
  10 dic 2026). Il README lo dice: "Developed with AI assistance." CurseForge: prima di
  usarlo, controllare le sue regole.

### 1.1.0 Beta (10 dic 2026)

- [x] Versione (`mod_version=1.1.0`) e voce in `CHANGELOG.md`.
- [x] Build pulita (`clean build --no-build-cache`) dalla storia riscritta: JUnit 143/143.
  Stesso jar, bit per bit, della build del 9 dic usata in concept-dev.
- [x] GameTest 65/65; prova del campo `units` in concept-dev (`docs/DIARIO.md`, 9 dic).
- [x] Release `v1.1.0` preparata su GitHub come **bozza** (pre-release; il tag `v1.1.0` nasce
  alla pubblicazione, sul commit `c972708`), con il jar allegato e il testo qui sotto. La bozza
  non si vede da fuori (pagina della release: 404 da anonimo).
- [ ] Pubblicare la bozza (dopo i permessi, scadenza 18 dic 2026).

Jar `farmers_exchange-neoforge-1.21.1-1.1.0.jar`:

| | |
|---|---|
| Dimensione | 210239 byte |
| SHA-1 | `95f2e0a762352794881ea25c134a2ea1347635f5` |
| SHA-512 | `0df3af32c045398da6fda30eb2547974c50da55732bb692593dd7ad4d6c8f1ec17606d118a15ed6a6b2091561b8865d6901662037b4d85a0a42fe781755635cc` |
| SHA-256 | `58664efbda21d2ef49b1a5c670dbb0ac036ae1c4cbb4957773ab34a8029b22fe` |

Voce per `modrinth.index.json` del .mrpack del pack (il formato vuole SHA-1, SHA-512,
dimensione e URL HTTPS; `github.com` è tra i domini ammessi da Modrinth). Il link funziona
solo dopo la pubblicazione della release:

```json
{
  "path": "mods/farmers_exchange-neoforge-1.21.1-1.1.0.jar",
  "hashes": {
    "sha1": "95f2e0a762352794881ea25c134a2ea1347635f5",
    "sha512": "0df3af32c045398da6fda30eb2547974c50da55732bb692593dd7ad4d6c8f1ec17606d118a15ed6a6b2091561b8865d6901662037b4d85a0a42fe781755635cc"
  },
  "env": { "client": "required", "server": "required" },
  "downloads": ["https://github.com/G4l1le07/farmers-exchange/releases/download/v1.1.0/farmers_exchange-neoforge-1.21.1-1.1.0.jar"],
  "fileSize": 210239
}
```

Testo della release (titolo "Farmers' Exchange 1.1.0 (Beta)"):

```markdown
A seasonal market for farming modpacks, for Minecraft 1.21.1 and NeoForge 21.1.265 or newer.
Made for the Cropolis modpack, usable in any pack.

Developed with AI assistance.

This is the first published version (1.0.0 was never released). Full changelog, in Italian: CHANGELOG.md.

### New in 1.1.0
- New `units` field in the `farmers_exchange:saturation` data map: how many pieces of its market one item is worth (a carrot crate: 9 carrots, a melon: 5 slices). A whole number from 1 up, 1 when missing. One crate pays and weighs on the market exactly like 9 carrots sold together, and afterwards a carrot is worth what it would be after 9 carrots.
- The tooltip, `/exchange market` ("Each one counts as 9 pieces on the market") and the KubeJS API use the same sums.
- The log warns when an entry has `units` above 1 but no `group`: that item would sell on a market of its own.
- Data packs without `units` work exactly as before.

### Requirements
- Serene Seasons 10.1+ (required)
- Optional: wd's Selling Bin 1.6+, Farming for Blockheads 21.1+, Create: Numismatics 1.1+, [Let's Do] Vinery 1.5+, KubeJS 2101+

Install it on the server; on clients it is recommended (prices in tooltips, padlocks on the market).

SHA-256 of the jar: `58664efbda21d2ef49b1a5c670dbb0ac036ae1c4cbb4957773ab34a8029b22fe`
```

## Dopo il rilascio

- [ ] Primo avvio del pack con il jar nuovo: nel log "wd's Selling Bin found", "Farming for
  Blockheads found", "Numismatics found" e, con le righe di KubeJS, "Market licenses: 11 items
  need one of 3 licenses"; "Out-of-season growth guard: 7/7 hooks active"; nessun "Could not hook".
- [ ] `/exchange market minecraft:wheat`: prezzo base e stagione giusti.
- [ ] Qualche vendita al Selling Bin: il prezzo scende; il giorno dopo risale.

## Quando tornare indietro

- Crash all'avvio o all'ingresso nel mondo.
- "Could not hook the sell method of wd's Selling Bin" o "Could not hook the market of
  Farming for Blockheads" con le versioni del pack.
- Prezzi sbagliati: vendite pagate 0, o prezzi che non risalgono.
- Monete sbagliate al mercato: si può spegnere la sola banca con
  `market.pay_from_bank = false`.
- Colture che non crescono quando dovrebbero (di stagione o sotto serra): si spegne la sola
  regola con `season.out_of_season_growth_guard = false`.

Come: rimettere il jar della versione precedente. Il salvataggio del mercato è
`data/farmers_exchange_market.dat` nel mondo; prima della rinomina del 25 nov 2026 era
`data/farmsim_core_market.dat`, e i due non si parlano.
