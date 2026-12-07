# Kara-Such-Algorithmus und Pixelkunst

[KleeblattSuche.java](KleeblattSuche.java) – JavaKara-Programm mit interaktivem Auswahlmenü.

## Verwendung

1. JavaKara öffnen und eine Welt vorbereiten.
2. Den Quellcode in die JavaKara-Programmierumgebung übernehmen.
3. Das Programm starten und im Eingabedialog eine Nummer auswählen.

| Nummer | Funktion |
| --- | --- |
| 0 | Beenden |
| 1 | Kleeblätter suchen und einsammeln |
| 2 | Smiley |
| 3 | Herz |
| 4 | Alien |
| 5 | Geist |
| 6 | Spirale |
| 7 | Schachbrett |

Für die Motive eine mindestens 7 × 7 Felder große Welt verwenden, am besten ohne Hindernisse in der Mitte. Kara zeichnet das Motiv zentriert. Vorhandene Blätter im erreichbaren Motivbereich werden bei Bedarf entfernt; außerhalb bleiben sie unverändert. Beim Suchmodus werden alle erreichbaren Blätter eingesammelt.

## Algorithmus

Die iterative Tiefensuche (DFS) speichert besuchte Felder und die noch zu prüfenden Richtungen. Kara umgeht Bäume und Pilze, verschiebt keine Pilze und kehrt zur Startposition und Startausrichtung zurück. Nicht erreichbare Motivfelder werden gemeldet.

Die Motive sind als 7 × 7 Zeichenraster gespeichert: `#` steht für ein Blatt, `.` für ein leeres Feld.

Der Code setzt die klassische JavaKara-API voraus. Ein Test in der originalen JavaKara-Anwendung steht noch aus.
