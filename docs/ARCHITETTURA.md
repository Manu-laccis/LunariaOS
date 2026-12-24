# LunariaOS+ — Fase 1: progettazione

## Scelta della piattaforma
Scrivere un kernel e i driver da zero non è realistico per telefoni reali. La base è Android (kernel Linux, AOSP):
1. **Ora:** shell LunariaOS+ come launcher installabile (Kotlin, Jetpack Compose).
2. **Poi:** app di sistema e servizi Lunaria.
3. **Più avanti:** immagine AOSP personalizzata. Richiede un PC Linux potente e un dispositivo con bootloader sbloccabile.

## Cosa fornisce la base
Kernel, processi, memoria, driver, file system, rete, sandbox, crittografia e aggiornamenti sono quelli di Android.
In questa fase LunariaOS+ non li modifica.

## Struttura attuale
- `MainActivity`: navigazione tra le schermate
- `Home`: orologio, ricerca, griglia app, dock
- `ControlCenter`: tema, torcia, volume, scorciatoie alle impostazioni
- `Notes`: blocco note locale
- `Logic`: logica pura con test

## Requisiti
Android 8.0 (API 26) o superiore.
