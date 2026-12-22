# Änderungen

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
