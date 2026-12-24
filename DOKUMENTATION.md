# Klassomat – Projekt- und Prüfdokumentation

Stand: Version 1.0.2 (Dezember 2026).

Diese Datei hält fest, was die App kann, wie sie aufgebaut ist, wie man sie baut und prüft und welche Regeln für Änderungen gelten. Wer später etwas ändert, soll nicht nochmals dieselbe Arbeit machen müssen.

---

## 1. Was die App ist

Minimalistische Offline-App „Klassomat“ für Lehrpersonen. Vier Bereiche in einer unteren Navigationsleiste (ab 840 dp Breite: Leiste links):

- **Gruppen** – drei Modi: «Gruppen bilden» (mit Misch-Animation: Platzhalter-Karten mit schnell wechselnden Namen und leichtem Wackeln, danach erscheinen die fertigen Gruppenkarten nacheinander; ein Tipp auf eine Gruppenkarte zeigt die Gruppe gross), «Kind auswählen» (Zufallsauswahl ohne Wiederholung; während des Ziehens flackern die Namen, das gezogene Kind erscheint mit einem kleinen Pop; mit eingeschalteter fairer Auswahl kommen Kinder zuerst, die lange nicht gezogen wurden) und «Reihenfolge» (die ganze Klasse in zufälliger, nummerierter Reihenfolge – zum Vorlesen, Präsentieren, Aufrufen oder für Ämtli; die Zeilen erscheinen nacheinander). Sobald ein Ergebnis gezeigt wird (Gruppen, gezogenes Kind oder Reihenfolge), sind die Einstellungen (Kinder/Anwesenheit und Gruppengrösse) ausgeblendet; «Anpassen» (Gruppen und Reihenfolge) bzw. «Zurücksetzen» (Ziehen) holen sie zurück. Die Einteilung lässt sich auf zwei Arten wählen (Umschalter «Kinder pro Gruppe» / «Anzahl Gruppen»): Bei «Kinder pro Gruppe» gibt man die Gruppengrösse an (z. B. 3 für 3er-Gruppen), bei «Anzahl Gruppen» die gewünschte Zahl der Gruppen; die Kinder werden dann gleichmässig verteilt. Zur Einstellung gehören Schnellwahl-Chips 2–6 und der Stepper, darunter zeigt eine Zeile das Ergebnis (z. B. «Ergibt 4 Gruppen: 3, 3, 3, 2 Kinder»). In der Ergebnis-Ansicht startet ein breiter Knopf «Gruppenpuzzle starten» (mit Puzzle-Symbol) das **Gruppenpuzzle** (Jigsaw- bzw. Expertenmethode) und wechselt mit «Stammgruppen anzeigen» wieder zu den Stammgruppen: Jede Puzzle-Gruppe erhält ein Mitglied aus jeder Stammgruppe (der erste aus jeder Stammgruppe, der zweite usw.); die Kinder stehen in der Reihenfolge der Stammgruppen (das Kind aus Gruppe 1 zuerst, dann aus Gruppe 2 usw.). Jede Gruppe hat eine Farbe (die acht Rad-Farben, ab der neunten Gruppe wiederholt): Der Farbpunkt und der Gruppenname zeigen sie. Die Kinder behalten im Puzzle ihre ursprüngliche Farbe (Punkt neben dem Namen = Farbe der Stammgruppe), so sieht man, wie die Gruppen neu durchmischt wurden. Rahmen und Gruppenname der Puzzle-Karten sind einheitlich neutral (wie die übrigen Karten); nur die Punkte tragen Farben. In der grossen Ansicht (`GroupZoom`) wischt man nach links oder rechts, um durch alle Gruppen zu blättern; ein Tipp oder Zurück schliesst sie. Die grosse Ansicht zeigt nur Namen, Gruppenfarbe und Gruppennummer – nie Stärke oder Partner.
- **Zeit** – je eine Stoppuhr pro anwesendem Kind mit Rundenzeiten; in den Einstellungen (Darstellung) wählbar zwischen **Karten** (eine Karte pro Kind, per Langdruck und Ziehen verschiebbar, Reihenfolge wird gespeichert) und **Liste** (die Kinder untereinander in einer Karte mit einer kompakten Zeile pro Kind: Name und Zeit links, die Rundenzeiten zwischen Namen und Knöpfen, Stopp/Start/Weiter, Runde und Zurücksetzen rechts in derselben Zeile; die Zeilenhöhe bleibt gleich, wenn Rundenzeiten dazukommen; so sind viele Kinder gleichzeitig sichtbar). Die Rundenzeiten stehen in einem Zweispalter aus gleich breiten, zentrierten Zellen (in der Liste zwischen Name/Zeit und Knöpfen, in der Karte neben der Zeit); bei mehr als vier Runden wächst die Zeile bzw. Karte. Auch in der Liste lässt sich eine Zeile per Langdruck verschieben (wie eine Karte; die Reihenfolge wird gespeichert). Der Hauptknopf «Alle starten» wird zu einem roten «Alle stoppen», sobald eine Uhr läuft; stoppen hält alle Zeiten an, ohne sie zu löschen. Danach heisst er «Weiter» und setzt alle Uhren bei ihren gespeicherten Zeiten fort; «Zurücksetzen» löscht die Zeiten (mit Rückfrage). Oben steht dieselbe aufklappbare Kinderliste wie auf dem Gruppen-Tab: Wer als abwesend markiert ist, bekommt keine Stoppuhr (und eine entfernte Uhr kommt nicht zurück). Sobald eine Uhr Daten hat, wandert die Kinderliste ans Ende von Liste bzw. Raster.
- **Zufall** – fünf Werkzeuge in einem Raster; ein Tipp öffnet das Werkzeug, der Pfeil oben links führt zurück zur Übersicht: **Glücksrad** (vier vorbereitete Felder; Felder hinzufügen, entfernen, umbenennen, mit Symbol und Farbe versehen – Text und Symbol sind freiwillig, ein Feld kann auch nur ein Symbol oder nur seine Farbe zeigen –, nach oben/unten verschieben; Tipp auf das Rad oder «Drehen» startet den Lauf), **Würfel** (1–6 klassische Würfel, Tipp auf die Würfel oder «Würfeln», bei mehreren Würfeln mit Summe), **Zufallszahl** (untere und obere Grenze 0–9999, beide eingeschlossen; 1–10 Zahlen pro Ziehung; optional ohne Wiederholung in einer Serie mit «Neue Serie»), **Bingo** (zwei Arten: **Zahlen** 1–90, Bereich anpassbar, oder **Wörter** aus einer eingefügten Wortliste – ein Wort pro Zeile oder mit Komma getrennt, höchstens 200 Wörter je 40 Zeichen; jede Zahl bzw. jedes Wort nur einmal, letztes Ergebnis gross und hervorgehoben; im Zahlenmodus alle Zahlen des Bereichs aufsteigend als Chips, die gezogenen farbig, im Wörtermodus die gezogenen Wörter als Chips; «Zurücksetzen»; bei ausgeschöpfter Serie keine weitere Ziehung; nach der ersten Ziehung werden die Einstellungen ausgeblendet (schlichter Blick auf das Ergebnis), «Zurücksetzen» blendet sie wieder ein) und **Münzwurf** (Münze nach der 5-Franken-Münze: beide Seiten silbern mit Rand und Perlkreis; Kopf = Bildseite mit Helvetia als Frau (langes Haar, Stirnband, Ohrring, Halskette, Kleid, Gesicht nach rechts), Umschrift «CONFOEDERATIO HELVETICA» im Halbrund; Zahl = Wertseite: schlichtes Serif-«5 FR.» über dem gefüllten Wappenschild mit hellem Schweizer Kreuz und der Jahreszahl «2026» darunter; Tipp auf die Münze oder «Münzwurf»). Die Glücksrad-Felder werden gespeichert, die übrigen Ergebnisse leben nur in der Sitzung. Erneutes Tippen auf den aktiven Tab «Zufall» schliesst das offene Werkzeug und führt zurück zur Werkzeugauswahl.
- **Einstellungen** – fünf aufklappbare Bereiche: Klassen, Kinder, Gruppierung, Darstellung (Erscheinungsbild, Akzentfarbe, Zeitansicht Karten/Liste), Sicherung / Import. Ein offener Bereich ist an der Akzentfarbe (Titel, dickerer Rahmen, Chevron) erkennbar; sein Inhalt steht in derselben Karte, getrennt durch dezente Trennstriche (Liste statt vieler Boxen). Ganz unten steht klein und hellgrau die Versionsnummer (`Klassomat 1.0.2`).
- **App-Verknüpfungen:** Langes Drücken auf das App-Symbol zeigt «Gruppen» und «Zeit». Beide öffnen die App direkt im jeweiligen Tab – auch wenn sie schon läuft.

Rahmenbedingungen (nicht verletzen):

- Kotlin, Jetpack Compose, Material 3. Wenige Abhängigkeiten, kleiner Code, lokale Speicherung.
- **Keine Internet-Berechtigung.** Im Manifest steht keine; die einzige im APK ist das von core-ktx eingefügte `ch.klassomat.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- Telefon und Tablet, Akzentfarbe wählbar, Hell / Dunkel / System.
- Schweizer Schreibweise („ss“ statt „ß“) in allen Texten.
- Stärke pro Kind darf im Gruppen-Tab **nicht** sichtbar sein. Auch der Schalter „Nach Stärke mischen“ steht nur in den Einstellungen, nicht im Gruppen-Tab.
- Kinderliste (Anwesenheit) ist standardmässig eingeklappt; sie steht auf dem Gruppen-Tab und auf dem Zeit-Tab und zeigt überall denselben Stand. Während Gruppen gezeigt werden, sind die Einstellungen ausgeblendet („Anpassen“ / „Neu mischen“).
- **Mehrere Klassen:** Jede Klasse hat eigene Kinder, eigene Anwesenheit und einen eigenen Nummernkreis. In den Einstellungen wählt man die aktive Klasse, legt eine neue an, benennt um oder entfernt sie (mit Rückfrage; die letzte Klasse bleibt). Ein Klassenwechsel leert Gruppen, Ziehen und Uhren. Gruppierung und Darstellung gelten für alle Klassen.
- **Einstellungen übersichtlich:** fünf aufklappbare Bereiche – Klassen, Kinder, Gruppierung, Darstellung, Sicherung / Import. Jede Kopfkarte zeigt Titel und eine Kurzinfo (z. B. aktive Klasse und Anzahl Klassen, Anzahl Kinder, Stärke- und Geschlechter-Modus, Theme und Akzentfarbe). Standardmässig ist alles zu; ein Tipp öffnet, ein weiterer schliesst. Der Zustand überlebt Tab-Wechsel und Drehen (`SettingsSession` in `AppModel`).
- **Sicherung / Import:** Backup als JSON (alle Klassen und Einstellungen; laden ersetzt alles nach Rückfrage) und CSV für Excel (Kinder der aktiven Klasse: `Name;Geschlecht;Stärke`, `;` als Trennzeichen, BOM). CSV-Import legt immer eine neue Klasse an (Name = Dateiname ohne Endung, z. B. `3b.csv` → «3b»; ohne Namen → «Klasse N»; schon vergeben → «3b 2») und macht sie aktiv. Alles läuft über die Android-Dateiauswahl (SAF): keine Speicher-Berechtigung, kein Netz. Ein echtes `.xlsx` gibt es nicht, das bräuchte eine zusätzliche Bibliothek.
- Alle Kennungen tragen den Namen Klassomat: Paket `ch.klassomat.app`, Daten-Theme `Theme.Klassomat`, Compose-Theme `KlassomatTheme`, Farbfunktion `klassomatColors`, Datendatei `klassomat.json`, Signaturschlüssel `klassomat`, APK-Namen `klassomat-1.0.2*.apk`.

### Gruppierungsregeln (Priorität, nie ändern ohne Grund)

1. Ausschlussregeln nie verletzen (sonst unlösbar).
2. Bevorzugte Partner zusammen.
3. Geschlechter-Mix nur im Modus „Gemischt“ („Getrennt“ = reine Jungengruppen und Mädchengruppen, „Zufall“ = Geschlecht egal).
4. Stärke möglichst ausgeglichen (abschaltbar).
5. Zufall.

Gruppen möglichst gleich gross (`round(n / groupSize)`, mindestens 1). Bei „Getrennt“ werden die Grössen über beide Geschlechter ausgeglichen. Unlösbare Fälle werden **klar angezeigt** (`InfeasibleCard`). Abwesende Kinder werden überall übersprungen (Gruppen, Ziehen, Zeit).

Geschlecht: **J = Junge, M = Mädchen**. Mehrere Kinder werden auf einmal nur mit Name, Geschlecht, Stärke angelegt; Partner und Ausschlüsse setzt man danach pro Kind.

---

## 2. Design-Richtlinien und Leitplanken

### Design-Richtlinien

- **Vorbild:** hochwertiger, moderner, Apple-inspirierter Look. Die gestalterische Qualität von Apple-Apps ist das Vorbild, aber ohne iOS künstlich nachzubauen. Die App soll sich wie eine hochwertige native Android-App anfühlen.
- **Haltung:** minimalistisch, elegant und aufgeräumt; klare visuelle Hierarchie.
- **Typografie und Raum:** hochwertige, gut lesbare Schrift; grosszügige Abstände; dezente Rundungen.
- **Farbe:** harmonisch und zurückhaltend; subtile Transparenz- und Tiefeneffekte nur, wo sie sinnvoll sind.
- **Einheit:** gleiche Symbole und Gestaltungselemente überall; alle Bereiche sind visuell und funktional konsequent einheitlich.
- **Bewegung:** flüssige, hochwertige Animationen; spannend, aber nicht übertrieben. Sie dürfen Berechnung und Bedienung nicht unnötig verzögern.
- **Zurückhaltung:** keine unnötigen dekorativen Elemente, keine überladenen Menüs.
- **Geräte:** Smartphone und Android-Tablet müssen beide optimal funktionieren. Die Gruppenansicht muss auch für Kinder gut lesbar sein (grosse Namen) und bei Projektion auf eine Wandtafel oder einen grossen Bildschirm gut wirken.
- **Umsetzung in Klassomat:** `Theme.kt` ist die einzige Quelle für Farben und Schriften; 8 Akzentfarben, Hell / Dunkel / System; Karten mit Haarlinie und leichtem Schatten; Hintergrund mit zartem Verlauf in die Akzentfarbe; schwebende Navigationsleiste (unten am Telefon, ab 840 dp Breite seitlich); adaptive Raster für Gruppen und Stoppuhren (Gruppen: kompakte Karten, ab 280 dp verfügbarer Breite zwei Spalten, sonst so viele Spalten wie passen); im Zufall-Tab ein Kachelraster (zwei Spalten am Telefon, drei am Tablet); alle vier Tabs nutzen dieselben Bausteine: Inhalt bis `MAX_CONTENT_WIDTH` = 640 dp zentriert, Seitenrand 20 dp, gemeinsamer Titel `ScreenTitle`, Kartenform `CARD_SHAPE` (24 dp) und Rahmenlinie `neutralCardBorder()`, ein Stepper `CountStepper`, ein Schalter `Segmented`, ein Knopf `PillButton`, dieselbe Kopfzeile für Kinderliste und Einstellungs-Bereiche (48-dp-Chevron, 220/180 ms); nur die Ergebnis-Ansicht der Gruppen nutzt bewusst schmale Ränder (12 dp), damit möglichst viele Gruppen Platz haben; kurze Animationen (`SHUFFLE_MS`, `DRAW_MS`, Glücksrad 3,8 s, Würfel-Pop, Münzwurf 0,65 s), die nur das Ergebnis zeigen und es nie beeinflussen.
- **Bewegung:** eine ruhige, einheitliche Sprache – Tab-Wechsel blendet ein und gleitet 1/60 der Höhe hoch (220 ms), ein Zufall-Werkzeug wird von rechts hereingeschoben und wieder hinaus (ca. 200 ms), die drei Modi des Gruppen-Tabs und der Wechsel zwischen Steuerung und Ergebnis blenden ein und gleiten leicht (ca. 200 ms), Einstellungen (Anwesenheit) blenden aus, sobald ein Ergebnis da ist, Einstellungs-Bereiche klappen auf und zu wie die Kinderliste (`expandVertically`/`shrinkVertically`, ca. 200 ms), antippbare Karten drücken sich leicht zusammen (0,98, Feder), dazu die Ergebnis-Animationen (Mischen mit Platzhalter-Karten, Karten erscheinen nacheinander mit Feder, Ziehen mit flackernden Namen und Pop, Reihenfolge-Zeilen nacheinander, Rad, Würfel, Bingo-Pop, Münze). Alle Bewegungen laufen nur über `graphicsLayer`/`AnimatedVisibility`/`AnimatedContent` und ändern nie ein Ergebnis.

### Leitplanken

**Grundsatz:** So wenig wie möglich, so viel wie nötig – und das dafür kompromisslos gut. Keine unnötigen Funktionen, kein unnötiger Code und keine unnötige technische Komplexität.

- **Nur der Auftrag:** ausschliesslich die beschriebenen Funktionen bauen. Keine erfundenen Funktionen, keine unnötigen Komfortfunktionen.
- **Einfachheit:** jede Umsetzung kritisch prüfen: Geht sie einfacher, schneller, kleiner oder wartbarer, ohne Funktion oder Zuverlässigkeit zu verlieren? Keine unnötigen Abstraktionen oder komplizierten Architekturen, keine doppelten Umsetzungen oder Daten.
- **Ressourcen:** maximale Geschwindigkeit und Reaktionsfähigkeit, minimaler Speicher-, CPU- und Ressourcenverbrauch, möglichst kleine APK, so wenig externe Abhängigkeiten wie möglich.
- **Technik:** native Android-App mit Kotlin und Jetpack Compose. Aktuelle stabile Technologien und Bibliotheken nur, wenn sie einen konkreten Mehrwert bieten.
- **Offline und Datenschutz:** volle Offline-Funktion, zuverlässige lokale Speicherung, datenschutzgerechte Kinderdaten. Keine Internet-Berechtigung.
- **Aufbau:** genau vier Hauptbereiche (Gruppen, Zeit, Zufall, Einstellungen), keine zusätzlichen Hauptbereiche oder unnötigen Untermenüs.
- **Gruppierung:** Ausschlussregeln nie stillschweigend verletzen (unlösbare Fälle klar anzeigen); Partner bevorzugen; Geschlechter-Mix nur im Modus „Gemischt“; Stärke nur, wenn eingeschaltet; Zufall bleibt. Gruppen möglichst gleich gross, Rest gleichmässig verteilen.
- **Zeit:** monotone Zeitquelle; Zeit nie anhand von Oberflächen-Updates zählen; Messung bleibt bei Display aus und im Hintergrund korrekt; keine unnötigen Hintergrundprozesse.
- **Zielkonflikt-Regel:** bei Widersprüchen in dieser Reihenfolge entscheiden: 1. korrekte und zuverlässige Funktion, 2. Geschwindigkeit, 3. kleiner Ressourcenverbrauch und kleine App, 4. sauberer, wartbarer Code, 5. einheitliches Design, 6. flüssige Animationen.

**Weitere Leitplanken** (ebenfalls dauerhaft):

- Schulische Stärke und Partnernamen nie im Gruppen-Tab zeigen – die Kinder sollen das nicht sehen. Auch der Schalter „Nach Stärke mischen“ steht nur in den Einstellungen.
- Sobald Gruppen gezeigt werden, sind die Einstellungen ausgeblendet („Anpassen“ / „Neu mischen“).
- Kinderliste (Anwesenheit) standardmässig eingeklappt, auf dem Gruppen- und dem Zeit-Tab; abwesende Kinder werden überall übersprungen.
- Geschlecht: J = Junge, M = Mädchen. Modi: „Getrennt“, „Zufall“, „Gemischt“.
- Akzentfarbe wählbar, Hell und Dunkel; alles leicht editierbar und wartbar.
- Beim Gruppenbilden möglichst viele Gruppen zeigen: ab 280 dp verfügbarer Breite zwei Spalten (auch am Telefon), kompakte Karten und Abstände – ohne die Schriftgrösse der Namen zu verkleinern.
- Schweizer Schreibweise („ss“).

---

## 3. Aufbau

Die App besteht aus 29 Kotlin-Dateien mit zusammen 6'196 Zeilen (Produktion); das Paket ist `ch.klassomat.app`, alle Quellen liegen in `app/src/main/java/ch/klassomat/app/`. Eine Verantwortung pro Datei:

| Datei | Aufgabe |
|---|---|
| `Model.kt` | Datenbausteine (`AppData`, `SchoolClass`, `Kid`, `NewKid`, `Gender`, `GenderMode`, `GroupRule` (`BySize(size)`/`ByCount(count)`)), `ThemeMode`, `Accent`/`Accents`, `WheelField` mit `DEFAULT_WHEEL`), Verknüpfungen (Partner/Ausschlüsse symmetrisch), Klassen (`addClass`, `importClass`, `renameClass`, `removeClass`, `selectClass`), Kinder (`addKid`, `addKids`, `updateKid`, `removeKid`, `moveKid`), Anwesenheit (`withPresent`, `allPresent`), faire Zufallsauswahl (`Kid.lastPicked`, `SchoolClass.drawRound`, `withPicked`, `nextDrawRound`, `afterDraw`, `afterDrawReset`), Abgeleitetes (`activeClass`, `kids`, `absent`, `presentKids`, `withGroupSize`, `effectiveGroupSize`, `groupRule` aus `groupByCount` und dem wirksamen Wert), JSON lesen/schreiben als **Version 2** (`DATA_VERSION = 2`, `toJson`, `appDataFromJson`, `dataVersionOf`, `wheelFromJson`; alte Dateien mit `kids`/`nextId`/`absent` auf oberster Ebene werden zu «Klasse 1») |
| `Grouping.kt` | Reiner Algorithmus (`Grouper.groups(kids, rule: GroupRule, ...) → Result(groups, infeasible)` mit `GroupRule.BySize` oder `GroupRule.ByCount`; `sizesFor(kids, rule, ...)` liefert dieselben Gruppengrössen für die Vorschau), `shuffled`, `jigsawGroups`, `baseGroupIndex`, `randomOrder`, `pickFair`, `pickUniform`; JVM-testbar |
| `Random.kt` | Reine Zufallsfunktionen (`randomNumbers`, `uniqueNumbers`, `uniqueWords`, `rollFaces`, `coinFlip`, `wheelIndexAt`, `wheelTargetRotation`), Grenzen (`NUMBER_LIMIT`, `BINGO_LIMIT`, `BINGO_WORD_MAX`, `BINGO_WORD_LENGTH`, `BINGO_WORD_TEXT_MAX`, `DICE_MAX`, `NUMBER_COUNT_MAX`), `parseWordList`, `numberInput`, `rangeError`, `enum RandomTool` (Titel der fünf Werkzeuge) |
| `Stopwatch.kt` | Reine Stoppuhr (Daten + `elapsed`, `toggle`, `lap`), keine Android-Abhängigkeit |
| `Transfer.kt` | Reine CSV-Helfer (`kidsToCsv`, `parseKidsCsv`, `csvFileName`, `classNameFromCsvFile`) |
| `Store.kt` | Datei `filesDir/klassomat.json` + `.bak`; Schreiben auf einem Daemon-Thread (`klassomat-store`), geordnet, mit atomarem Schreiben (Temp-Datei + Umbenennen) und Fallback; Migration alter Formatversionen beim Laden mit Sicherung `<name>.v<alte>.bak` (siehe Abschnitt 4) |
| `State.kt` | Sitzungszustände für Gruppen, Ziehen und Zeit: `DrawSession` (Ziehen), `GroupSession` (Gruppen-Tab: `tab`, `groups`, `infeasible`, `shuffling`, `shuffleRun`, `showingGroups`, `order`, `puzzle`, `puzzleGroups`), `TimeSession` (Uhren); alles Compose-Zustand, nichts wird gespeichert |
| `RandomStates.kt` | Sitzungszustände der Zufall-Werkzeuge: `WheelState` (Spin auf der Sitzungsuhr, `SPIN_MS = 3800`, `remainingMs`, `angleNow` für nahtloses Weiterdrehen beim erneuten Öffnen), `DiceState`, `NumberState`, `BingoMode`/`BingoState`, `CoinState`, `RandomSession` (offenes Werkzeug + fünf Zustände); nichts wird gespeichert |
| `Theme.kt` | Farben (hell/dunkel), 8 Akzentfarben (`AccentColors`, `AccentsByKey`, `accentColors`), `GroupPalette` (8 Rad-/Gruppenfarben), `WheelYellowInk` (Schriftfarbe auf dem gelben Radfeld), Typografie, `KlassomatTheme`, `LocalIsDarkTheme`, `ThemeMode.isDark()` |
| `Ui.kt` | App-weite Bausteine: `AppCard` (mit `highlighted`, Druck-Feder), `HintCard`, `Segmented(compact)` (ab drei Optionen kleinere Schrift), `PillButton` (50 dp, `danger`), `CountStepper` (48-dp-Ziele; Gruppengrösse, Würfelanzahl, Anzahl Zahlen, Bingo-Grenzen), `ScreenTitle`, `MAX_CONTENT_WIDTH` (640 dp), `CARD_SHAPE` (24 dp), `neutralCardBorder()`, `DialogFrame`, `DialogActions`, `SelectChip` (Pillen-Chip für Anwesenheit, Grösse, Klassen, Partner/Ausschluss, Wörter), `ColorSwatch` (Farbkreis mit Ring und Haken), `ConfirmDialog` (Rückfrage und Meldung), `NumberChip` (grosse/small gezogene Zahl oder Wort), `NumberField` (einzelliges Zahlenfeld für Zufallszahl und Bingo-Grenzen), `SizeChip` (runde Schnellwahl der Gruppengrösse, 48 dp, Radio-Semantik), `SectionDivider` (dünne Trennlinie in Einstellungs-Bereichen) |
| `Icons.kt` | Eigene Vektor-Icons (`AppIcons`: Add, ArrowBack, ArrowDownward, ArrowUpward, Check, Close, Delete, Extension, KeyboardArrowDown, PlayArrow, Refresh, Warning) – keine Material-Icons-Bibliothek |
| `RandomGlyphs.kt` | Einfache Canvas-Symbole der Zufall-Kacheln (`ToolGlyph`: Rad, Würfel, Raute, Raster, Münze; keine Icon-Bibliothek) |
| `BackupIo.kt` | Text über die Dateiauswahl lesen/schreiben (`readTextFromUri`, `writeTextToUri`), Dateiname (`displayNameFromUri`) |
| `AppModel.kt` | `AndroidViewModel`: besitzt `data` (aus `Store`), `group`, `draw`, `time`, `settings` (`SettingsSession`: offene Einstellungs-Bereiche), `random` (`RandomSession`) und `attendanceOpen`; `change(...)` aktualisiert den Zustand, leert Gruppen (ausser `clearGroups = false`) und speichert; `onCleared` schliesst den `Store`; Methoden für Kinder, Anwesenheit, Klassen, Darstellung, Gruppen (`buildGroups`, `setGroupPuzzle`, `adjustGroups`, `finishShuffle`, `shuffleOrder`), Ziehen (`drawKid`, `finishDraw`, `resetDraw`), Uhren (`startAll`, `stopAll`, `continueAll`, `resetAll`), Radfelder (`addWheelField`, `updateWheelField`, `removeWheelField`, `moveWheelField`), Backup/CSV (`replaceAll`, `importClass`) |
| `App.kt` | `Tab` (Gruppen, Zeit, Zufall, Einstellungen), `AppRoot`/`AppContent`: Theme, Hintergrundverlauf, `Scaffold`, untere Navigationsleiste bzw. seitliche Leiste ab 840 dp, Tab-Wechsel mit Einblenden/Hochgleiten, `selectTab` (Tipp auf «Gruppen» führt bei gezeigten Gruppen zur Auswahl; erneutes Tippen auf «Zufall» schliesst das Werkzeug), App-Verknüpfungen über `initialTab`/`tabRequest` |
| `MainActivity.kt` | Dünne Verdrahtung: Edge-to-Edge, `AppModel` per `viewModels()`, Statusleisten-Symbole folgen dem Theme (`onDarkTheme`), App-Verknüpfungen (`OPEN_GROUPS`/`OPEN_TIME` in `onCreate`/`onNewIntent`) |
| `Groups.kt` | Gruppen-Tab (Aufbau und Steuerung): drei Modi (Gruppen bilden, Kind auswählen, Reihenfolge; Wechsel per `AnimatedContent`), `AttendanceCard` (auch vom Zeit-Tab genutzt, mit optionalem `modifier`; ausgeblendet, sobald ein Ergebnis gezeigt wird), Gruppen-Steuerung (`CountStepper` mit Obergrenze = Anzahl anwesender Kinder, Schnellwahl-Chips 2–6 nur bis zu dieser Zahl, «Gruppen bilden» erst ab 2 anwesenden Kindern, sonst «Mindestens 2 Kinder nötig»), Misch-Animation (`MixStage`/`MixCard` mit wechselnden Namen und Wackeln, `SHUFFLE_MS = 900`), `InfeasibleCard`, `BackHandler` zurück zur Auswahl, `groupColor` (8 Farben), `ColorDot`, `ScreenColumn`; Ergebnis-, Zieh- und Reihenfolge-Ansicht in `GroupResult.kt` |
| `GroupResult.kt` | Ergebnisansicht des Gruppen-Tabs: `ResultHeader` (Puzzle-Knopf, «Anpassen», «Neu mischen»), `GroupResult` (Wechsel Misch-Animation ↔ Ergebnis), `GroupGrid`/`GroupCard` (Puzzle mit neutralem Rahmen und Stammfarben-Punkten, Karten erscheinen nacheinander mit Feder), `GroupZoom` (Vollbild-Dialog: grosse, scrollbare Karte mit Farbpunkten, `HorizontalPager`, Tippen oder Zurück schliesst); Ziehen und Reihenfolge in `GroupPlay.kt` |
| `GroupPlay.kt` | Zieh- und Reihenfolge-Modus des Gruppen-Tabs: `DrawCard` (Ziehen mit `DRAW_MS = 650`, `ShuffleName`/`PickedName`, gezogene Kinder), `OrderCard`/`OrderRow` (Reihenfolge, «Anpassen»/«Nochmal mischen», Zeilen erscheinen nacheinander) |
| `Time.kt` | Zeit-Tab: Karten- oder Listenansicht (`AppData.timeList`) mit `LazyVerticalGrid`/`LazyColumn`, Kopf mit «Alle starten» / rotem «Alle stoppen» / «Weiter» und «Zurücksetzen» (Rückfrage), Anwesenheitskarte oben bzw. nach dem ersten Start am Ende, Karten und Listenzeilen mit Name, Zeit (`formatTime` aus `Model.kt`), Runden-Chips im Zweispalter (`LapGrid`/`LapWrap`), Zurücksetzen-Symbol, Start/Stopp/Weiter und «Runde», Langdruck-Verschieben mit Auto-Scroll (`DragReorderState`, `Modifier.dragReorder`, `moveKid`) für Karten und Liste, eine Frame-Uhr (`withFrameNanos`), `ListDivider` |
| `Tools.kt` | Zufall-Tab: Kachelraster über `RandomTool.entries` (`ToolGlyph`, 2 Spalten am Telefon, 3 ab 840 dp), Übergang Raster ↔ Werkzeug per `AnimatedContent` (von rechts hinein und hinaus), fester Kopf mit Zurück-Pfeil im Werkzeug |
| `Wheel.kt` | Glücksrad (Canvas-Rad `WheelCanvas` mit 8 Farben, 8 Symbolen ★ ♪ ? ! ♥ ☺ ✎ ⚑, Beschriftung links gedreht, Feldliste und Dialog, `SPIN_MS = 3800`, Ergebnis und Zielwinkel vor der Animation) |
| `Dice.kt` | Würfel (1–6 klassische Canvas-Würfel in `FlowRow`, 76/64/52 dp, graue Fläche, Tipp auf die Karte oder «Würfeln», Roll-Animation mit Feder-Pop, «Summe N», eigene Karte «Anzahl Würfel») |
| `NumberTool.kt` | Zufallszahl (Grenzen 0–9999, 1–10 Zahlen, «Ohne Wiederholung», Serie) |
| `Bingo.kt` | Bingo (Zahlen 1–90 bzw. eigene Grenzen, Wörter aus Liste, letzte Zahl 100 sp / letztes Wort gross, im Zahlenmodus alle Zahlen aufsteigend als Chips mit farbigen gezogenen Zahlen, Wörter als gezogene Chips, Einstellungen nach der ersten Ziehung ausgeblendet) |
| `CoinTool.kt` | Münzwurf (Silber-Disc, Rand, Perlkreis; Kopf = Helvetia mit Umschrift «CONFOEDERATIO HELVETICA»; Zahl = Wertseite mit «5 FR.» über dem Wappenschild mit Schweizer Kreuz und «2026»; `FLIP_MS = 900`, vier Umdrehungen (Seiten wechseln variabel, letzte halbe Umdrehung zeigt das Ergebnis), Ergebnis erst nach der Animation sichtbar, beim Öffnen ist bereits eine Seite (Kopf oder Zahl) zu sehen) |
| `CoinArt.kt` | Münzbilder für den Münzwurf: `CoinFace`, `drawHelvetia`, `drawValue`, `arcText` (5-Franken-Münze, Kopf- und Wertseite) |
| `Settings.kt` | Einstellungen: Gerüst mit vier aufklappbaren Bereichen (`SettingsSection`, `AppCard(highlighted)`), Klassen (Chips, Neu/Umbenennen/Entfernen mit Rückfrage), Kinder (Liste mit Trennstrichen, Einzel- und Mehrfach-Dialog, Löschrückfrage), Gruppierung (`ToggleRow` für Stärke und faire Auswahl, Geschlechter), Darstellung (Erscheinungsbild, Akzentfarbe mit 48-dp-Swatches, Zeitansicht Karten/Liste); fünfter Bereich Sicherung / Import in `SettingsBackup.kt`; kleiner Versionshinweis am Ende (`Klassomat 1.0.2`, aus `BuildConfig.VERSION_NAME`) |
| `SettingsBackup.kt` | Einstellungen, Bereich Sicherung / Import: `BackupContent` (Backup speichern/laden mit Rückfrage und Meldungsdialog, CSV exportieren/importieren über `ActivityResultContracts.CreateDocument`/`OpenDocument`; beim CSV-Import wird der Klassenname aus dem Dateinamen ohne Endung und ohne Präfix `klassomat-` gebildet) |
| `GroupingTest.kt` usw. | siehe Testtabelle unten |

Dialoge liegen in `rememberSaveable` (überleben Drehen und Prozess-Tod). `DialogFrame`: `DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)`, dann `Box(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp))` – so schrumpft der Dialog über der Tastatur statt nach oben zu rutschen.

Touch-Ziele sind überall mindestens 48 dp gross (u. a. `Segmented`-Zellen, `PillButton`, `CountStepper`-Schaltflächen, Grössen-Chips, Stoppuhr-Knöpfe, Reset-Icon, Swatches, «Alle da», Kinder-Chips, Chevron-Köpfe). Alle Aktionsknöpfe (`PillButton`) sind einheitlich 50 dp hoch; die Höhe wird nicht an einzelnen Aufrufen gesetzt. Die Gruppengrösse hat zwei gekoppelte Bedienelemente auf denselben Wert: Schnellwahl-Chips 2–6 (48-dp-Ziele, gefüllt in Akzentfarbe) und `CountStepper` (−/+); beide zeigen denselben Wert, der Stepper deckt auch Werte über 6 ab.

### App-Icon

- Ein Master-Bild, **nur lokal**, nicht im Repository (`.gitignore` schliesst es aus): `tools/icon-klassomat-light.webp` (helle Kachel, dunkler matter Würfel mit hellen Zeichen: Kinder, Uhr, Würfel-Augen).
- `tools/make_icons.py` (braucht Pillow, z. B. `pip3 install --target ~/tools/pylibs pillow`, Aufruf `PYTHONPATH=~/tools/pylibs python3 tools/make_icons.py [tools/icon-klassomat-light.webp]`) schneidet den Würfel aus dem Master und wirft die Kachel (Platte mit Schatten) weg. Der Würfel wird über die Helligkeit gefunden (dunkel im hellen Master, hell im invertierten); helle Zeichen auf den Würfelflächen werden als Löcher erkannt und gefüllt, der weiche Schatten bleibt aussen vor. Die dunkle Fassung entsteht aus demselben Bild mit umgekehrten Farben (kein Metall-Look): dunkler Hintergrund, heller Würfel, dunkle Zeichen. Die helle Fassung wird zu den Standard-Ressourcen `res/mipmap-{mdpi…xxxhdpi}/…`, die dunkle zu den Night-Ressourcen `res/mipmap-night-{mdpi…xxxhdpi}/…`. Gedacht ist das so: Der Launcher nimmt bei hellem System-Theme das helle Symbol und bei dunklem das dunkle; es gilt die Systemeinstellung, nicht das Theme in der App. Ob ein Launcher die Night-Ressourcen wirklich beachtet, liegt bei ihm: Der AOSP-Launcher3 (API 30) zeigte im Test in hellem und dunklem Systemmodus das helle Symbol (Icon-Cache). Sicher ist die helle Fassung; das dunkle Symbol erscheint nur bei Launchern, die die Night-Ressourcen des Symbols auswerten. Symbole im Theme-Stil (Android 13+) nutzen die eigene Vektor-Silhouette `ic_launcher_monochrome`.
  - `ic_launcher.webp` (48…192 px): Fläche in `@color/ic_launcher_background` (`#F2F2F7` hell, `#0B0B0D` dunkel), darauf der Würfel auf 62 % der Fläche (`CUBE_LEGACY`), mittig; aussen **transparente abgerundete Ecken** (Radius 22,5 %). Ohne transparente Ecken meldet Lint `IconLauncherShape` („Launcher icons should not fill every pixel of their square region“).
  - `ic_launcher_foreground.webp` (108…432 px, entspricht 108 dp): nur der Würfel, mittig auf 50 % der Fläche (`CUBE_FOREGROUND`), aussen transparent. Den Hintergrund liefert der Launcher aus `@color/ic_launcher_background`, die Form gibt seine Maske (Kreis, Squircle) vor; so entsteht kein zweiter Rahmen im Symbol. Der Würfel liegt ganz in der 66-dp-Zone.
  - `ic_splash_foreground.webp` (108…432 px): nur der Würfel, mittig auf 44 % der Fläche (`CUBE_SPLASH`), aussen transparent; so bleibt er in der runden Splash-Maske (zwei Drittel der Fläche) ohne Kante.
- Format WebP: alle 30 Icon-Dateien zusammen 104 KB; darum ist die APK kleiner und das Repository klein. Android unterstützt WebP mit Transparenz seit API 18. Jede Datei wird vom Skript so gespeichert, dass sie möglichst höchstens 5'500 Byte gross ist (Qualität sinkt von 95 in 5er-Schritten bis 60; die Splash-Würfel bleiben etwas grösser, weil sie nicht stärker verkleinert werden sollen).
- `res/mipmap-anydpi-v26/ic_launcher.xml`: Hintergrund `@color/ic_launcher_background` (`#F2F2F7` in `values/colors.xml`, `#0B0B0D` in `values-night/colors.xml`), Vordergrund = `@mipmap/ic_launcher_foreground`, `monochrome` = `@drawable/ic_launcher_monochrome` (eigene weisse Vektor-Silhouette des Würfels mit Uhr und Augen-Kreisen, die Android 13+ für Symbole im Theme-Stil einfärbt; ein Farbbild wäre dort ein einfarbiger Klotz).
- Startbildschirm (Android 12+): `res/values-v31/themes.xml` setzt `android:windowSplashScreenAnimatedIcon` direkt auf das Bitmap `@mipmap/ic_splash_foreground` (nur der Würfel, kein adaptives Symbol) und `android:windowSplashScreenBackground` auf `@color/window`. Ein adaptives Symbol an dieser Stelle liess SystemUI auf dem API-31-Emulator leer (`SplashScreenView: drawable: null`); mit dem Bitmap erscheint der Würfel.
- Nach einem neuen Master-Bild: Skript laufen lassen, Lint, Launcher in hell und dunkel sowie Splash prüfen.

### Tests (`app/src/test/java/ch/klassomat/app/`, 10 Dateien, 126 Tests)

| Datei | Tests | Inhalt |
|---|---|---|
| `GroupingTest.kt` | 27 | Ausschlüsse, Partner, Geschlechter-Modi, Gleichverteilung, Stärke, Zufall, unlösbar |
| `ModelTest.kt` | 21 | JSON-Rundreise, alte/defekte Daten, Verknüpfungen, Anwesenheit, Klassen getrennt, Migration alter Dateien, Verschieben (`moveKid`), CSV-Import als neue Klasse, Fair-Historie pro Klasse, `fairDraw`-Schalter, Ablauf einer Zieh-Runde, Zeitansicht `timeList` |
| `SessionTest.kt` | 20 | `GroupSession` (inkl. `infeasible`, `shuffleRun`, `shuffleOrder`/`randomOrder`, Puzzle mit `jigsawGroups`, `baseGroupIndex`, Umschalten, Mischen im Puzzle-Modus), `DrawSession` (`pickFair`, `pickUniform`, Fair aus) |
| `RandomLogicTest.kt` | 10 | Zufallszahl-Grenzen, `uniqueNumbers`, Würfel, Münzwurf, Rad-Geometrie (`wheelIndexAt`/`wheelTargetRotation`), Rad-Gleichverteilung, `parseWordList`, Bingo-Wörter, `numberInput`, `rangeError` je Ursache |
| `RandomStateTest.kt` | 13 | `RandomSession.openTool`/`closeTool`, `RandomTool`-Titel, Würfel-, Zahlen-, Bingo- und Münz-Zustand (Serien, Ausschöpfen, Sperren mit Grund, Zurücksetzen), Rad-JSON (Rundreise, altes Backup, Felder nur mit Symbol/Farbe, kaputte Einträge), Glücksrad-Uhr |
| `StopwatchTest.kt` | 8 | `elapsed`, `toggle`, `lap`, negative Zeit |
| `TimeSessionTest.kt` | 7 | Start/Stopp/Weiter, Runden nur bei Lauf, unabhängige Uhren, `startAll`, `stopAll`, `continueAll`, `resetAll` |
| `TransferTest.kt` | 6 | CSV-Rundreise inkl. Quoting, `,`/Tab/BOM/Kopfzeile, Geschlechterwörter und Stärke-Grenzen, leere Eingabe, Klassenname aus Dateiname, Dateiname |
| `StoreTest.kt` | 8 | Speichern/Laden, Reihenfolge, `.bak`-Fallback, leerer/defekter Inhalt, Speichern nach `close()`, kaputte Hauptdatei zerstört gute Sicherung nicht |
| `MigrationTest.kt` | 6 | Migration einer alten Datei (Version 0/1) auf Version 2, einmalige Sicherung `<name>.v0.bak`, idempotentes Laden, `.bak`-Quelle, neuer unbekannter Stand bleibt unangetastet, Fehlerfall lässt Original stehen |

Die Tests laufen auf der JVM (JUnit 4 + `org.json` Testabhängigkeit). `AppModel` selbst wird nicht direkt getestet (braucht Android-`Application`); seine Logik steckt in den testbaren Sitzungen (`State.kt`), `Random.kt`, `Stopwatch`, `Grouping`, `Model`, `Store` und `Transfer`.

---

## 4. Daten und Speicherung

- Datei: `filesDir/klassomat.json` (JSON, Format **Version 2** mit Feld `"version": 2`). Gespeichert werden: `classes` (Liste aus `id`, `name`, `nextId`, `absent`, `drawRound`, `kids`), `activeClassId`, `groupSize`, `groupByCount` (`false` = «Kinder pro Gruppe»), `groupCount` (Anzahl Gruppen bei `groupByCount = true`, Standard 4), `useStrength`, `fairDraw`, `genderMode` (`Separate`/`Random`/`Mixed`), `theme` (`System`/`Light`/`Dark`), `accent` (Schlüssel), `timeList` (Zeitansicht: `false` = Karten, `true` = Liste), `wheel` (Liste aus `label`, `symbol`, `color` 0–7); jedes Kind mit `id`, `name`, `level`, `gender`, `lastPicked`, `preferred`, `excluded`. Fehlende Felder in alten Dateien erhalten die Standardwerte (`fairDraw` = an, `drawRound` = 1, `lastPicked` = 0, `timeList` = `false`, `wheel` = vier Felder Rot/Blau/Grün/Gelb).
- **Migration (versioniert und idempotent):** Dateien ohne `version` oder mit Version < 2 werden beim Laden über `appDataFromJson` gelesen und beim ersten Laden migriert (`Store.migrate`): Die Originalbytes werden einmal als `<name>.v<alte>.bak` gesichert (nur wenn diese Sicherung noch nicht existiert), danach wird die migrierte Version 2 atomar in die Hauptdatei geschrieben. Schlägt das Schreiben fehl, bleibt die Hauptdatei unangetastet und die Migration läuft beim nächsten Laden erneut. Ein bereits migriertes File (Version 2) wird beim Laden nicht mehr verändert. Eine höhere, unbekannte Version wird wie der aktuelle Stand gelesen und nicht überschrieben. Alte Dateien mit `kids`/`nextId`/`absent` auf oberster Ebene werden zu einer Klasse «Klasse 1». Backup-Dateien prüft `backupFromJson`: Nur Dateien mit bekanntem Aufbau (Liste `classes` oder alte Liste `kids` auf oberster Ebene) werden angenommen; fremdes oder leeres JSON (z. B. `{}` oder nur `version`) ergibt `null` und wird mit «Die Datei ist kein gültiges Klassomat-Backup.» abgelehnt.
- Backup = `toJson()` der ganzen Daten. CSV-Import legt über `importClass` immer eine neue Klasse an (Name aus dem Dateinamen ohne Endung und ohne Präfix `klassomat-`, z. B. `klassomat-3b.csv` → «3b»), macht sie aktiv und füllt sie mit den Kindern (Partner/Ausschlüsse leer, Geschlecht und Stärke aus der Datei); Gruppen, Ziehen und Uhren werden dabei geleert.
- Die Reihenfolge der Kinder in der aktiven Klasse wird mitgespeichert. Verschieben auf dem Zeit-Tab (`moveKid`) ändert nur die Reihenfolge und lässt Gruppen, Uhren und Zieh-Zustand unverändert.
- Nicht gespeichert (Sitzung, in `State.kt` bzw. `RandomStates.kt`): Gruppen-Ergebnis, Misch-Zustand, Zieh-Zustand, Reihenfolge (`GroupSession.order`) und Puzzle-Gruppen (`GroupSession.puzzle`, `puzzleGroups`), Stoppuhren (`TimeSession`), offene Einstellungs-Bereiche (`SettingsSession`), die offene Kinderliste (`AppModel.attendanceOpen`) und der ganze Zufall-Zustand (`RandomSession`: offenes Werkzeug, Rad-Winkel und -Ergebnis, Würfel, Zufallszahl, Bingo, Münze). Sie überleben Tab-Wechsel und Drehen, aber nicht den Prozess-Tod. Nur der gewählte Tab (`rememberSaveable` in `App.kt`) überlebt das Drehen.
- Schreiben (`Store`): Die Daten werden auf einem einzelnen Daemon-Thread (`klassomat-store`) geordnet geschrieben; nur der neueste Stand wird geschrieben. Jede Datei entsteht atomar über eine Temp-Datei (`<name>.tmp`) und Umbenennen. Vor dem Ersetzen der Hauptdatei wird die bisherige, lesbare Hauptdatei als `.bak` gesichert; eine kaputte Hauptdatei überschreibt die gute Sicherung nicht. Nach `close()` (in `AppModel.onCleared`) wird direkt geschrieben. Laden: Hauptdatei → `.bak` (wird bei alter Version in die Hauptdatei migriert, die Sicherung bleibt) → leerer Datenbestand.
- Beim Laden werden unbrauchbare Verknüpfungen (unbekannte IDs, Selbstbezug, Partner ∩ Ausschluss) entfernt; `nextId` wird mindestens `max(id) + 1`.
- Gruppen werden bei jeder Datenänderung geleert (`change()` → `group.clear()`), nicht aber bei Design-Änderungen und Rad-Änderungen (`setTheme`, `setAccent`, `setTimeList`, `renameClass`, Rad-Änderungen mit `clearGroups = false`). Rad-Änderungen, Klassenwechsel und Backup laden löschen das alte Rad-Ergebnis; Zufallswerkzeuge sind sonst unabhängig voneinander und von Gruppen, Uhren und Zeichnen. Anwesenheit ändern oder Kind entfernen räumt zusätzlich Uhr und Zieh-Zustand auf (`forgetKid`). Klasse wechseln, Klasse anlegen/entfernen und Backup laden leeren Gruppen, Ziehen und Uhren; `replaceAll` speichert sofort.

---

## 5. Build und Werkzeuge

### Versionen

| Teil | Version |
|---|---|
| Gradle (Wrapper) | 9.9.4 |
| Android Gradle Plugin | 9.5.3 (eingebautes Kotlin; **kein** `org.jetbrains.kotlin.android`) |
| Kotlin Compose-Plugin | 2.4.21 |
| Compose BOM | 2026.12.00 |
| `compileSdk` | `release(37) { minorApiLevel = 2 }` (Block-Syntax nötig, Compose 1.13 braucht 37.1+) |
| `targetSdk` / `minSdk` | 37 / 26 |
| core-ktx / activity-compose | 1.20.0 / 1.13.1 |
| JDK | 17 (`~/tools/jdk`, OpenJDK 17.0.21.1) |
| Build-Tools | 37.0.0 (aapt2, apksigner); Plattformen android-35, android-37.0, android-37.2 |

Hinweise: Gradle 9.9.4 liegt über der von KGP 2.4.21 getesteten Obergrenze (9.7.0), baut aber ohne Warnung. AGP 9 kennt kein `kotlinOptions`. `app/lint.xml` ignoriert `ObsoleteSdkInt` für `src/main/res/mipmap-anydpi-v26`, weil aapt2 `<adaptive-icon>` in `mipmap-anydpi` nicht annimmt. `BuildConfig` ist eingeschaltet (`buildFeatures.buildConfig = true`); die Einstellungen lesen daraus `VERSION_NAME` für den kleinen Versionshinweis.

### Befehle

```bash
cd <Projektordner>
export JAVA_HOME=$HOME/tools/jdk PATH=$HOME/tools/jdk/bin:$PATH ANDROID_HOME=$HOME/tools/android-sdk
J="-Dorg.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8 --console=plain --max-workers=1 -Dorg.gradle.parallel=false"

./gradlew testDebugUnitTest $J          # 126 Tests
./gradlew assembleDebug $J              # app/build/outputs/apk/debug/app-debug.apk
./gradlew lintDebug $J                  # app/build/reports/lint-results-debug.txt: "No issues found."
./gradlew assembleRelease $J -x lintVitalAnalyzeRelease -x lintVitalReportRelease -x lintVitalRelease
```

- Release wird mit R8 verkleinert (`isMinifyEnabled`, `isShrinkResources`); die `lintVital…`-Aufgaben werden dabei übersprungen (Lint läuft separat als `lintDebug`). R8 verkürzt auch die Ressourcennamen; im APK heisst das adaptive Icon z. B. `res/BW.xml`, die Icon-Dateien `res/*.webp`.
- Danach APKs nach `dist/` kopieren und prüfen:
  ```bash
  cp app/build/outputs/apk/release/app-release.apk dist/klassomat-1.0.2.apk
  cp app/build/outputs/apk/debug/app-debug.apk    dist/klassomat-1.0.2-debug.apk
  apksigner verify --print-certs dist/klassomat-1.0.2.apk
  ```
  `dist/klassomat-1.0.2.apk` muss byte-gleich mit `app-release.apk` sein.

### Signierung

`keystore.properties` im Projektstamm (nicht im Repository, in `.gitignore`) mit `storeFile=keystore/klassomat.jks`, `storePassword`, `keyAlias=klassomat`, `keyPassword`; der Schlüssel liegt in `keystore/klassomat.jks` (auch ignoriert). Zertifikat: `CN=Klassomat, O=Klassomat, C=CH`, SHA-256 `e40c385d…`. Debug- und Release-APK haben verschiedene Signaturen: vor einem Wechsel `adb uninstall ch.klassomat.app`, sonst schlägt `adb install -r` fehl. Die Release-APK ist nicht `debuggable` (kein `run-as`).

### Stand der Artefakte (Version 1.0.2)

Die folgenden Angaben beschreiben das veröffentlichte Release v1.0.2.

- `dist/klassomat-1.0.2.apk`: 1'612'205 Byte, sha256 `91004afbe0c1768e9249ab8b2d665afdea1b919c88cc8ff43b3517da76788a07`, V2-signiert mit `CN=Klassomat, O=Klassomat, C=CH` (Zertifikat-SHA-256 `e40c385d…`), Paket `ch.klassomat.app`, Label „Klassomat“, versionName 1.0.2, versionCode 3, compileSdk 37, targetSdk 37. Die Datei ist byte-gleich mit `app/build/outputs/apk/release/app-release.apk`. Enthält 30 Icon-Dateien als WebP (je 5 helle und 5 dunkle Legacy-Icons, adaptive Vordergründe und Splash-Vordergründe).
- `dist/klassomat-1.0.2-debug.apk`: 13'549'250 Byte, sha256 `0acdcf44e9cb849810c76af1d917f94edc95f8f332b091508a71a3172e580d3c`.
- Geprüft: 126 JVM-Tests grün (0 Fehler, 0 übersprungen), Lint-Bericht „No issues found.“, Debug- und Release-Build erfolgreich, `apksigner verify` ok (V2, `CN=Klassomat`), `dist/` byte-gleich mit den Build-Ausgaben.
- Repository: `github.com/moritzkeller12-beep/Klassomat` (öffentlich), Release `v1.0.2` mit dem Asset `klassomat-1.0.2.apk` (1'612'205 Byte, sha256 `91004afb…8a07`). Im Repository sind Quellen, Ressourcen (inkl. aller 30 Icon-Dateien), `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` (damit ein frischer Clone direkt mit `./gradlew` baut), `tools/make_icons.py`, `README.md`, `LICENSE`, `CHANGELOG.md` und diese Doku; **nicht** enthalten: Schlüssel, `keystore.properties`, `local.properties`, Build-Ausgaben, APKs, `dist/`, `.github/` und das Master-Bild `tools/icon-klassomat-light.webp` (in `.gitignore`).

---

## 6. Prüfung

### Stand der Prüfung

- **Prüfrunden (zusammengefasst):** Neun interne Prüfrunden mit unabhängigem Prüfbericht (Spec, Design, Correctness, Quality). Alle gemeldeten Code- und Doku-Punkte sind behoben: Glücksrad-Ergebnis erst nach dem Stopp und nahtloses Weiterdrehen beim erneuten Öffnen (mit Test), Gruppen-Regel und Vorschau aus einer Quelle (`GroupRule`), Chip-Bausteine mit 48 dp und gemeinsamer Pill-/Farbhilfe (`ChipPill`, `chipColors`), Werkzeuge, Sitzungen, Gruppen- und Einstellungsansichten in eigenen Dateien, CSV-Klassenname ohne Präfix `klassomat-`, Import-Hygiene, Doku und README nachgeführt. Letzter Stand: Spec 9, Design 9, Correctness 9, Quality 9. Offen bleiben nur drei Punkte, die dieses Emulator-Setup für keine App darstellen kann: dunkles Launcher-Icon auf AOSP, Splash-Icon und monochromes Themed-Icon.
- **JVM-Tests:** 126 Tests in 10 Dateien, grün (siehe Tabelle in Abschnitt 3).
- **Lint:** `lintDebug` meldet „No issues found.“
- **Build:** Debug- und Release-Build erfolgreich; Release-APK V2-signiert (`CN=Klassomat, O=Klassomat, C=CH`); `dist/` byte-gleich mit den Build-Ausgaben.
- **Gerät (Emulator API 30, Debug- und Release-APK, helle und dunkle Darstellung, 12 Kinder):** Gruppen bilden (4 Gruppen · 12 Kinder), Kind auswählen (Ziehen, 11 von 12), Reihenfolge, Gruppenpuzzle (3 Gruppen mit je 4 Kindern, Stammgruppen zurück), Zoom (öffnen/schliessen/wischen), Zeit-Karten (Alle starten/stoppen, laufende Zeiten, Rotation mit laufenden Uhren: Zeiten liefen weiter), Zeit-Liste, Langdruck-Verschieben in Karten und Liste (Reihenfolge in der Datei gespeichert), alle fünf Zufall-Werkzeuge, Einstellungen (Kinder, Klassen, Darstellung, Versionshinweis am Ende), dunkles Thema, kleines Gerät (320 × 568 dp) und Tablet (900 × 1280 dp: Leiste links, 4 Gruppenspalten, 3 Werkzeugspalten), Backup speichern/laden (Datei in Downloads, Rückfrage «1 Klasse, 12 Kinder», wiederhergestellt), CSV-Export (BOM, Semikolon, `klassomat-Klasse-1.csv`) und CSV-Import (`testklasse.csv` → neue Klasse «testklasse» mit Lina und Max, aktiv, in `klassomat.json` Version 2 gespeichert). Kein `FATAL` im Logcat. Die Migration einer alten Datei wurde beobachtet: alte Datei → `"version":2`, `klassomat.json.v0.bak` (1'498 Byte) und `.bak` vorhanden. Die Release-APK (R8) wurde zusätzlich auf API 29 und 36 installiert und gestartet. Später auf API 30 nachgeprüft: Grössen-Chips 2–6 samt Vorschau, Klassen- und Anwesenheits-Chips, Einstellungen mit Abschnittstrenner, Sicherung / Import, CSV-Import von `klassomat-3b.csv` → «Neue Klasse «3b» mit 2 Kindern erstellt.» (Lina, Max), Backup speichern (1'489 Byte) und Backup laden mit Rückfrage und vollständiger Wiederherstellung, alle fünf Zufall-Werkzeuge, Zeit mit Zurücksetzen-Rückfrage; kein `FATAL` im Logcat.
- **Zusätzlich geprüft:** alle 8 Rad-Farben, Karten-Rayon/Ränder, Fehlermeldungen der Rückfragen („Alle Zeiten zurücksetzen?“, „Kind entfernen?“, „Klasse entfernen?“, „Backup laden?“), Zeit-Anzeige mit Stunden, „1 Gruppe · 3 Kinder“, App-Verknüpfungen «Gruppen» und «Zeit».

### Noch nicht auf Gerät geprüft (nur auf echtem Gerät sinnvoll)

1. **Android 15/16 auf einem echten Gerät:** Tastatur in beiden Dialogen (Gboard/Samsung), Drehen mit offener Tastatur, TalkBack (insbesondere die Ansage «Offen»/«Geschlossen» der Einstellungs-Bereiche).
2. **Android 8–9 (API 26–28):** minSdk-Untergrenze (Edge-to-Edge, Statusleiste).
3. **Grosse Gruppen (20–30 Kinder):** Gruppenraster und Reihenfolge auf dem Gerät (die Kinderliste in den Einstellungen wurde mit 24 Kindern auf Telefon und Tablet geprüft; die JVM-Tests decken den Algorithmus ab).
4. **Fremde Tastaturen** (andere Höhen-/Inset-Meldungen).
5. **Grosse Schriftgrössen, schmale Displays unter 360 dp, Framezeiten.**

### Umgebungs-Effekte (keine App-Fehler)

- **API-36-Emulator zeigt nie eine Tastatur:** `mInputShown=true`, `mIsInputViewShown=false`, Log `ImeTracker … STATUS_TIMEOUT`; auch in der System-Suche reproduziert. Tastatur/Dialog wurde deshalb auf API 29 und 30 geprüft.
- **`screencap` im Querformat** liefert ein gedrehtes Bild (mit Pillow um ±90° drehen).
- **Nach `wm size`/`wm density`** startet die Activity neu; Statusleiste/Navigationsleiste zeigen kurz ein altes Bild. Kein Fehler bei echter Drehung.
- **Langsamer Emulator:** nach Drehung 4–6 Sekunden warten, bevor man ein Bild beurteilt; `uiautomator dump` dauert auf API 29 ca. 30–60 s. Immer nur ein Emulator gleichzeitig (`adb emu kill`).
- `adb install -r` auf die Release-APK mit Debug-APK schlägt fehl (Signatur); vorher deinstallieren.
- Der AOSP-Launcher kürzt das Label in der App-Liste („Klasso…“) und zeigt das Icon in einem dunklen Kreis; das ist Launcher-Verhalten, kein App-Fehler.
- Das Dateiauswahlfenster (DocumentsUI) nahm im Emulator keine Tipp-Befehle auf den Dateizeilen an; die Auswahl geschah per Tastatur-Navigation (Eigenheit des Emulators).

### Nützliche Gerätebefehle

```bash
adb install -r dist/klassomat-1.0.2.apk
adb shell am start -W -n ch.klassomat.app/.MainActivity
adb install -r app/build/outputs/apk/debug/app-debug.apk     # gleiche Signatur wie vorher nötig
adb shell run-as ch.klassomat.app cat files/klassomat.json   # nur Debug-APK
adb exec-out screencap -p > bild.png                         # Screenshot
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml   # Texte + Koordinaten
adb shell input tap X Y / text "Anna" / keyevent 4 / swipe …

# Drehen erzwingen
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1   # 0 = hochkant; danach zurückstellen

# Prozess-Tod mit offenem Dialog (rememberSaveable prüfen)
adb shell settings put global always_finish_activities 1
adb shell input keyevent 3
adb shell am start -n ch.klassomat.app/.MainActivity
adb shell settings put global always_finish_activities 0

# Andere Grössen
adb shell wm size 640x1136; adb shell wm density 320     # 320-dp-Handy
adb shell wm size 900x1280; adb shell wm density 160     # Tablet, Leiste links
adb shell wm size reset; adb shell wm density reset
```

### Emulator einrichten

1. JDK 17 und Android-cmdline-tools nach `~/tools/jdk` bzw. `~/tools/android-sdk`; `sdkmanager` akzeptiert Lizenzen.
2. Pakete: `platform-tools`, `emulator`, `build-tools;37.0.0`, `platforms;android-37.2` (und 37.0/35), `system-images;android-30;default;x86_64` (für IME-Tests empfohlen), `system-images;android-29;default;x86_64`, `system-images;android-36;default;x86_64`.
3. **X11-/Pulse-Bibliotheken:** Der Emulator startet ohne X11 nicht (`libX11.so.6: cannot open shared object file`). Ohne root lösbar: Ubuntu-noble-Pakete `libx11-6`, `libxcb1`, `libxau6`, `libxdmcp6`, `libbsd0`, `libmd0` sowie für `qemu-system-x86_64`: `libxext6`, `libxi6`, `libdbus-1-3`, `libdrm2`, `libnspr4`, `libnss3`, `libpng16-16t64`, `libpulse0`, `libxkbfile1` und deren Laufzeitabhängigkeiten nach `~/tools/xlibs` entpacken und `LD_LIBRARY_PATH` setzen (siehe `emu2.sh`).
4. AVD anlegen: `echo no | avdmanager create avd -n test -k "system-images;android-30;default;x86_64" -d pixel_5 --force`.
5. Start (headless): `emulator -avd test -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -memory 2048 -cores 2 -accel on`.
6. Auf Boot warten: `adb shell getprop sys.boot_completed` liefert `1`. Dauer: API 30 ca. 1–2 Min., API 29 ca. 4 Min., API 36 ca. 4 Min. Bei API 36 erscheint einmal „System UI isn't responding“ → „Wait“ tippen.

Checkliste für einen Gerätetest: Kinder anlegen (mehrere, mit Tastatur) → Drehen im Dialog → Gruppen in allen drei Modi mit Ausschluss/Partner/abwesend → Mischen und Tab-Wechsel → unlösbarer Fall → Ziehen bis alle gezogen → Uhren starten/Runde/Stopp/«Weiter»/«Zurücksetzen»-Rückfrage und Drehen währenddessen → Dunkel mit Statusleiste → Icons ansehen.

---

## 7. Regeln für spätere Änderungen

- Design-Richtlinien und Leitplanken (Abschnitt 2) gelten bei jeder Änderung. Bei Zielkonflikten gilt die Reihenfolge aus Abschnitt 2.
- Vor jeder Änderung an der Gruppierung: Priorität (Abschnitt 1) und die 27 `GroupingTest`-Fälle sind die Spezifikation.
- Nach jeder Codeänderung: Tests, Debug, Lint und Release bauen, APKs nach `dist/`, `apksigner verify`, `dist/klassomat-1.0.2.apk` gegen `app-release.apk` vergleichen; Doku-Zahlen und Artefakt-Hashes nachführen.
- Oberfläche geändert? Kurzer Emulator-Durchlauf (mindestens: Start, Dialog mit Tastatur auf API 30, Gruppen bilden, dunkles Thema, Zeit-Tab, Zufall-Tab mit allen fünf Werkzeugen) – auf API 30 ist die Tastatur sichtbar, auf API 36 nicht.
- Icon geändert? `tools/make_icons.py` neu laufen lassen, Lint muss „No issues found.“ liefern (sonst fehlen die transparenten Ecken), Icon im Launcher ansehen. Das Skript hält jede Datei unter 5'500 Byte.
- Repository frisch klonen und bauen: `./gradlew assembleDebug` (die Wrapper-JAR ist eingecheckt).
- Keinen neuen Dienst, keine Berechtigung, keine Bibliothek ohne Not hinzufügen; die App bleibt offline.
- Keine Partnernamen/Stärken im Gruppen-Tab anzeigen; die Schalter «Nach Stärke mischen» und «Fair auswählen» stehen nur in den Einstellungen. Die Einstellungen sind ein eigener Tab; hinter «Anpassen» liegen nur die Gruppen-Steuerung (Anwesenheit, Grösse, «Gruppen bilden») und «Neu mischen».
- Tests nicht abschwächen; neue Logik in reine Bausteine legen (`Grouping`, `Stopwatch`, Sitzungen in `State.kt`/`RandomStates.kt`, `Model`, `Store`, `Transfer`, `Random.kt`), damit sie JVM-testbar bleibt.
- Namensgebung: In der Oberfläche und in der Doku heisst es «Klasse» / «Klassen»; die Code-Bezeichner bleiben englisch (`SchoolClass`, `classes`, `ClassSection`).
- Klassen und Sicherung: Dateien nur über die Android-Dateiauswahl (SAF) lesen/schreiben, keine Speicher-Berechtigung, kein `.xlsx`. Die Einstellungen sind eine einfache `Column` in fester Reihenfolge (keine `LazyColumn`); Dialogzustände liegen in `rememberSaveable`, der offene Bereich in `SettingsSession`.
- Einstellungen: neue Bereiche als `SettingsSection` mit festem `key` in `SettingsTab` einhängen, Kurzinfo aktuell halten, standardmässig geschlossen lassen. Der kleine Versionshinweis bleibt am Ende (aus `BuildConfig.VERSION_NAME`, hellgrau, klein).
- App-Verknüpfungen: statische Shortcuts stehen in `res/xml/shortcuts.xml` (Aktionen `OPEN_GROUPS`/`OPEN_TIME`, Manifest-Verweis `android.app.shortcuts`). Ein neuer Shortcut braucht eine Aktion, einen Eintrag in `tabFromIntent` und einen passenden `Tab`.
- CSV-Import legt immer eine neue Klasse an; nie Kinder in die aktive Klasse mischen.
- «Fair auswählen» ist kein Gruppierungsregler: `setFairDraw` ändert nur die Einstellung und lässt Gruppen und Reihenfolge stehen (`clearGroups = false`).
- Zufallsauswahl: Fairness nur über `lastPicked`/`drawRound` (nicht über Zufall mit festen Positionen); neue Auswahl-Logik als reine Funktion (`pickFair`) testen. Eine neue Runde startet nur `AppModel.resetDraw` (nur bei eingeschalteter fairer Auswahl); `reset` in `DrawSession` bleibt reiner Sitzungszustand. Der Schalter `fairDraw` steht nur in den Einstellungen, nie auf dem Gruppen-Tab.
- Einstellungen: Jede Sektion ist eine Karte (`AppCard(highlighted = expanded)`); Inhalte liefern nur Listen/Blöcke ohne eigene Karte und trennen Zeilen mit `SectionDivider` (in `Ui.kt`). Der offene Zustand wird über Akzentfarbe/Rahmen im Kopf gezeigt, nicht über eine zweite Box, und liegt in `SettingsSession` (`AppModel.settings`), damit er Tab-Wechsel und Drehen überlebt. `stateDescription` gehört auf die anklickbare Kopfzeile, nicht auf die äussere Karte.
- Reihenfolge: `randomOrder` darf nie zweimal dieselbe Reihenfolge liefern; der Zustand gehört in `GroupSession.order` und wird bei `clear()` geleert. Neue Modi im Gruppen-Tab als weitere `Segmented`-Option und eigener Zweig in `Groups.kt` ergänzen.
- Zeit-Ziehen: Karten- und Listenansicht teilen `DragReorderState` und `Modifier.dragReorder` in `Time.kt`; Änderungen am Ziehen nur dort und an einer Stelle machen, nicht je Ansicht doppeln. Der Auto-Scroll-Effekt ist einer für beide Ansichten.
- Zeit-Tab: Verschieben ändert nur die Reihenfolge (`moveKid`, `clearGroups = false`) und darf Uhren, Runden und Gruppen nicht anfassen; Ziehen gibt es in Karten- und Listenansicht und es startet erst nach Langdruck, damit Start/Runde/Stopp und Scrollen normal bleiben. Die Ansicht (Karten/Liste) ist eine gespeicherte Einstellung (`AppData.timeList`, Standard Karten, `setTimeList` mit `clearGroups = false`); beide Ansichten nutzen denselben Kopf `TimeHeader` und dieselbe Uhr-Darstellung in `Time.kt`, damit sie sich nicht auseinanderentwickeln. Die Anwesenheitsliste steht oben, solange keine Uhr Daten hat, und wandert danach ans Ende von Liste bzw. Raster (`showAttendance = !anyData`). Beide Ansichten zeigen die Runden-Chips im Zweispalter aus gleich breiten, zentrierten Zellen (in der Liste zwischen Name/Zeit und den Knöpfen, in der Karte neben der Zeit). Die Knöpfe und die Zeit dürfen nicht abgeschnitten werden; die Zeile bzw. Karte wächst mit den Rundenzeiten. Gruppen-Tab: Die grosse Ansicht (`GroupZoom`) zeigt nur Namen, Gruppenfarbe und Gruppennummer – nie Stärke oder Partner.
- Gruppenpuzzle: `jigsawGroups` bleibt eine reine Funktion (ein Kind pro Stammgruppe je Puzzle-Gruppe, jedes Kind genau einmal; ungerade Grössen erlaubt). Die Reihenfolge der Kinder in einer Puzzle-Gruppe folgt der Reihenfolge der Stammgruppen (Kind aus Gruppe 1 zuerst, dann Gruppe 2 usw.) und wird nicht gemischt. Die Puzzle-Gruppen gehören zur Sitzung (`GroupSession.puzzle`, `puzzleGroups`), werden einmal pro Mischen berechnet und beim Umschalten beibehalten, bei `adjust`/`clear`/neuem Mischen ohne Puzzle verworfen. Die Gruppenfarbe kommt aus `groupColor` (acht Rad-Farben, wiederholt); sie ist rein visuell und ändert nie die Gruppierung. Im Puzzle bleibt der Punkt am Namen in der Stammfarbe (`baseGroupIndex`); Rahmen und Label sind neutral und einheitlich (in `GroupCard` und `GroupZoom` gleich). Der Puzzle-Knopf im Kopf ist ein breiter `PillButton` mit `AppIcons.Extension`, kein `Segmented`.
- Navigation: Ein Tipp auf den Tab «Gruppen» führt bei gezeigten Gruppen immer zur Auswahl (`adjustGroups` in `selectTab` in `App.kt`). Ein Tipp auf den aktiven Tab tut sonst nichts, ausser im Zufall-Tab: dort schliesst er das offene Werkzeug (`selectTab` in `App.kt`). Die System-Zurück-Taste führt in der Ergebnis-Ansicht der Gruppen zur Auswahl (`BackHandler` in `Groups.kt`) und schliesst im Zufall-Tab ein offenes Werkzeug (`BackHandler` in `Tools.kt`). Neue Tabs bleiben in `Tab`/`BottomBar`/`Rail` in `App.kt`; ein offenes Werkzeug bleibt beim Tab-Wechsel offen (nur der aktive Tab, der Zurück-Pfeil oder die Zurück-Taste schliesst es).
- Bewegung: ruhig und einheitlich, ohne neue Bibliothek – Tab-Wechsel `fadeIn` + leichtes `slideInVertically`, Werkzeug `AnimatedContent` (von rechts hinein, nach rechts hinaus), aufklappbare Bereiche `AnimatedVisibility` mit `expandVertically`/`shrinkVertically`, Gruppen-Modi und Steuerung/Ergebnis `AnimatedContent` mit sanftem Ein-/Ausblenden, Karten `graphicsLayer`-Druck (0,98, Feder), Ergebnis-Animationen wie beschrieben. Animationen ändern nie ein Ergebnis und laufen nie beim Zurückkehren erneut.
- Einstellungen ausblenden: Auf dem Gruppen-Tab sind die Anwesenheitskarte und die Gruppensteuerung ausgeblendet, sobald ein Ergebnis gezeigt wird (Gruppen, gezogenes Kind oder Reihenfolge); «Anpassen» (Gruppen, Reihenfolge) bzw. «Zurücksetzen» (Ziehen) holen sie zurück. Die Modi-Leiste bleibt immer sichtbar.
- Gruppen-Einstellung: `groupByCount` wählt zwischen «Anzahl Gruppen» (`groupCount`, `withGroupCount` begrenzt auf 1 bis zur Anzahl anwesender Kinder, `effectiveGroupCount`) und «Kinder pro Gruppe» (`groupSize`); beim Umschalten auf «Anzahl Gruppen» wird die Zahl passend zur aktuellen Gruppengrösse gesetzt. `AppData.groupRule` bündelt beides zu einem Wert (`GroupRule.BySize(effectiveGroupSize)` oder `GroupRule.ByCount(effectiveGroupCount)`), den `Grouper.groups` und `Grouper.sizesFor` als einzigen Regel-Parameter nehmen; `sizesFor` liefert dieselben Gruppengrössen wie die Gruppierung (auch im Modus «Getrennt») für die Vorschauzeile. Beide Werte werden gespeichert; alte Dateien starten im Modus «Kinder pro Gruppe» mit 4 Gruppen als Startwert.
- Gruppengrösse: `withGroupSize` begrenzt auf 2 bis zur Anzahl anwesender Kinder (`presentKids.size`, mindestens 2). Für Anzeige und Gruppenbildung gilt `effectiveGroupSize` (gespeicherter Wert, begrenzt auf die anwesenden Kinder); der gespeicherte Wert bleibt eine Wunschgrösse und wird nicht bei jeder Änderung umgeschrieben.
- Bedienung: Die Gruppen-Einstellung hat den Umschalter, den `CountStepper` und die Schnellwahl-Chips 2–6 (`SelectChip` in `Ui.kt`; die runde Grössen-Schnellwahl ist das eigene `SizeChip` in `Ui.kt`, aufgerufen in `Groups.kt`), alle auf denselben Wert; keinen weiteren Regler ergänzen, und neue Zahlenfelder mit −/+ nutzen `CountStepper` (nicht nachbauen). Aktionsknöpfe sind einheitlich 50 dp hoch (`PillButton`-Standard); Höhen nicht an einzelnen Aufrufen setzen. Touch-Ziele bleiben mindestens 48 × 48 dp.
- Einheitlichkeit: Neuer Inhalt aller Tabs bleibt auf `MAX_CONTENT_WIDTH` (640 dp) zentriert, nutzt 20 dp Seitenrand, `ScreenTitle`, `CARD_SHAPE` (24 dp), `neutralCardBorder()`, `AppCard`, `Segmented`, `PillButton`, `CountStepper`, `SelectChip`, `ColorSwatch`, `ConfirmDialog`, `NumberChip` und `SectionDivider`; keine eigenen Kopien dieser Bausteine anlegen (Chips sind überall `SelectChip` mit 48 dp Höhe, Namen dürfen dabei auf zwei Zeilen umbrechen; Farbkreise `ColorSwatch`; Rückfragen und kurze Meldungen `ConfirmDialog`). Kopfzeilen mit Chevron nutzen 48 dp und dieselbe Auf-/Zu-Bewegung wie `SettingsSection`.
- Glücksrad-Uhr: Der Lauf gehört zur Sitzung (`WheelState` misst die Zeit seit `spin()` über die injizierbare Uhr; `remainingMs()`/`finishIfDue()`). Ein `LaunchedEffect` in `RandomTab` (nicht im Werkzeug) beendet ihn; Schliessen des Werkzeugs oder Tabwechsel startet den Lauf nicht neu.
- Zufall-Tab: Ergebnisse immer vor der Animation festlegen; neue Zufallsideen nur über die reinen Funktionen in `Random.kt` und dasselbe `Random` (kein `Math.random()`, kein zweiter Generator in der Logik). Werkzeuge bleiben unabhängig voneinander; ein neues Werkzeug wäre ein Eintrag in `RandomTool`, eine Kachel über `RandomTool.entries`, ein Zweig im `when(tool)` in `Tools.kt` (`RandomTab`) und ein eigener kleiner Zustand in `State.kt` (`RandomSession`). Kurze Animationen (Rollen, Münze, Pop) laufen nur einmal pro neuem Ergebnis (`run`-Zähler, beim Öffnen gemerkt) und nie beim Zurückkehren; die geteilten Bedienelemente der Zufall-Werkzeuge stehen in `Ui.kt` und `Tools.kt`, jeder Zustand (`…State`) in `State.kt`, Grenzen und Fehlertexte in `Random.kt`. Glücksrad-Felder sind die einzigen gespeicherten Zufallsdaten (`AppData.wheel`, `WHEEL_COLOR_COUNT` = 8, mindestens zwei Felder); `changeWheel` nutzt `clearGroups = false`. Bingo kennt zwei Arten (`BingoMode`): Zahlen (Bereich, `uniqueNumbers`) und Wörter (eingefügte Liste, `parseWordList`, `uniqueWords`); beide Serien sind getrennt und leben nur in `BingoState`, die Wortliste wird nicht gespeichert. Die Einstellungen sind ausgeblendet, solange die aktive Serie ein Ergebnis hat (`started`), und erscheinen bei «Zurücksetzen» wieder. Grenzen der Wortliste (`BINGO_WORD_MAX`, `BINGO_WORD_LENGTH`, `BINGO_WORD_TEXT_MAX`) und das Einlesen stehen in `Random.kt`. Keine Bingo-Karten, keine Spielerverwaltung, keine Würfelvarianten.
- `.gitignore` nicht aufweichen; Schlüssel und `keystore.properties` bleiben draussen. Nichts pushen/deployen ohne ausdrücklichen Auftrag.
