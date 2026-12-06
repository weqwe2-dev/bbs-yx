# BBS YX – addon voor BBS Reforge (Fabric 1.21.1)

Een losse addon naast BBS Reforge. Er wordt niets aan BBS zelf veranderd.

## Wat kan het?

**POV** – kijk door de ogen van een acteur, mob of speler.
| Toets | Wat het doet |
|---|---|
| **G** | POV aan: je kijkt door de ogen van de acteur waar je naar kijkt. Nog een keer G = terug naar jezelf |
| **]** / **[** | Wissel naar de volgende/vorige acteur in de buurt |
| **H** | Wissel beeld: 1e persoon → van achter → van voren |
| **J** | Scene-menu openen |
| **K** | Scene afspelen stoppen |

Alle toetsen kun je wijzigen via Opties → Besturing → *BBS YX*.
Druk op **F1** om de tekst linksboven te verbergen tijdens het opnemen.

**Scenes** – meerdere scenes in één film, zonder steeds een nieuwe film te maken.
Een scene is een lijst camera-shots ("3 sec door de ogen van Steve, dan 2 sec van achter Alex").
Met *Speel alles* speel je alle scenes achter elkaar af, als één doorlopende film.

## Zo maak je een scene

1. Start je BBS-film zodat de acteurs in beeld zijn (of pauzeer hem).
2. Kijk naar een acteur (of druk G om in zijn POV te gaan) en druk op **J**.
3. Typ een scenenaam en klik **Nieuw**.
4. Kies de seconden en het beeld, en klik **+ Shot: <naam>**.
   Kijk je naar niets, dan wordt het een shot van je eigen camera ("Jij").
5. Sluit het menu, kijk naar de volgende acteur, druk weer J en voeg het volgende shot toe.
6. Start je BBS-film en klik **Speel scene** of **Speel alles**. De camera springt automatisch tussen de acteurs.

Scenes worden opgeslagen in `.minecraft/config/bbsyx/scenes.json`.

## Bouwen (een keer)

Je hebt **Java 21 (JDK)** nodig, bijvoorbeeld van https://adoptium.net.

1. Pak deze map uit.
2. Open een terminal/opdrachtprompt in de map.
3. Windows: `gradlew.bat build` · Mac/Linux: `./gradlew build`
   (De eerste keer downloadt hij Minecraft en Fabric, dat duurt een paar minuten.)
4. Pak `build/libs/bbs-yx-1.0.0.jar` (niet die met `-sources`).
5. Zet hem in je `mods`-map samen met **BBS Reforge** en **Fabric API** (voor 1.21.1).

Faalt de build op een versie? Zet dan in `gradle.properties` de nieuwste 1.21.1-versies
van https://fabricmc.net/develop neer.

## Goed om te weten

- POV werkt voor alles wat in Minecraft een *entity* is. Als BBS Reforge acteurs tijdens het
  afspelen als entity in de wereld zet, kun je erin kijken. Lukt G niet bij een acteur,
  laat het me weten: dan moet de addon BBS-code direct aanspreken.
- BBS maakt acteurs elke keer opnieuw aan, dus de addon zoekt ze terug op naam en type,
  en anders op de dichtstbijzijnde acteur van hetzelfde type. Geef acteurs een naam, dan gaat dit het best.
- Alleen client-side: werkt in singleplayer en op servers zonder dat de server iets nodig heeft.
