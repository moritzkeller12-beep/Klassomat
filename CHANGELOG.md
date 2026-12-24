# Änderungen

## 1.0.2 – 2026-12-23

- App-Icon: Es zeigt nur noch den Würfel, ohne Kachel, Rahmen oder Saum; die Kante übernimmt die Farbe des Würfels. Der Würfel ist überall gleich gross (62 % der sichtbaren Fläche) und mittig in der Sicherheitszone – im Launcher und im Splash (Android 12+), hell und dunkel. Die alten Kachel-Bitmaps (Legacy- und Splash-Icons) sind weg; Android 8+ nutzt überall das adaptive Icon.
- Glücksrad: Das Ergebnis erscheint erst nach dem Stopp der Dreh-Animation; wer das Rad mitten im Drehen erneut öffnet, dreht nahtlos weiter.
- Startbildschirm und App-Icon: helles und dunkles Launcher-Icon, monochrome Silhouette für Themed Icons (Android 13+) auf derselben Grösse wie der Würfel im Icon; der Startbildschirm (Android 12+) nutzt denselben Würfel-Vordergrund.
- Gruppen: Umschalter «Kinder pro Gruppe» / «Anzahl Gruppen»; die Schnellwahl 2–6 und die Vorschau («Ergibt 4 Gruppen: 3, 3, 3, 2 Kinder») gelten für beide Modi und passen immer zum Ergebnis.
- Einstellungen: Sicherung / Import ist ein eigener Bereich (Backup speichern/laden, CSV exportieren/importieren); CSV importieren legt immer eine neue Klasse an, ihr Name kommt ohne Endung und ohne Präfix `klassomat-` aus dem Dateinamen.
- Münzwurf: Kopf- und Wertseite als gezeichnete 5-Franken-Münze; Bingo zeigt im Zahlenmodus alle Zahlen aufsteigend.
- Interne Prüfrunden (zusammengefasst): neun Durchgänge mit unabhängigem Prüfbericht; behoben wurden Bedienfehler (Glücksrad, Chip-Abstände), die Struktur wurde aufgeräumt (Werkzeuge, Sitzungen, Gruppen- und Einstellungsansichten in eigenen Dateien, gemeinsame Bausteine in `Ui.kt`), Tests von 121 auf 126 ergänzt, Doku und README nachgeführt, auf dem Emulator (API 29–31) nachgeprüft, kein schwerer Fehler.

## 1.0.1 – 2026-12-22

- Einstellungen: kleine, hellgraue Versionsanzeige am Ende («Klassomat 1.0.1»).
- Münzwurf: Das Ergebnis erscheint erst nach der Dreh-Animation; die Münze dreht sich mehrmals mit wechselnden Seiten und landet auf dem Ergebnis. Beim Öffnen ist bereits eine Seite (Kopf oder Zahl) zu sehen statt einer neutralen Münze.
- Zufallszahl: Die Anzeige «übrig» zeigt wieder die Zahl statt eines Objektnamens.
- Bingo: Im Zahlenmodus werden alle Zahlen des Bereichs aufsteigend angezeigt; die gezogenen Zahlen sind farbig.
- Startbildschirm: Das Symbol zeigt nur den Würfel, ohne Kachelrand, damit nichts abgeschnitten wird.

## 1.0 – 2026-12-22

Erste öffentliche Version.

- Gruppen: Gruppen bilden, Kind auswählen (mit optionaler fairer Auswahl), Reihenfolge, Gruppenpuzzle, grosse Gruppenansicht.
- Zeit: Stoppuhr pro Kind mit Rundenzeiten, Karten- und Listenansicht, verschiebbare Reihenfolge, «Alle starten»/«Alle stoppen»/«Weiter»/«Zurücksetzen».
- Zufall: Glücksrad, Würfel, Zufallszahl, Bingo (Zahlen und Wörter), Münzwurf.
- Einstellungen: mehrere Klassen, Kinderverwaltung, Gruppierung, Darstellung (Hell/Dunkel/System, 8 Akzentfarben), Sicherung/Import (JSON-Backup, CSV).
- Datenformat Version 2 mit versionierter, idempotenter Migration alter Dateien und Sicherung `<name>.v<alte>.bak`.
- Vollständig offline, keine Internet-Berechtigung.
