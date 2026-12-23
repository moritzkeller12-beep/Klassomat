# Klassomat

Minimalistische Offline-App für Lehrpersonen: Gruppen bilden, Kinder auswählen, Reihenfolge ziehen, Stoppuhren führen und Zufallswerkzeuge nutzen. Gebaut mit Kotlin und Jetpack Compose (Material 3).

Die App läuft vollständig offline und hat **keine Internet-Berechtigung**. Alle Daten bleiben lokal auf dem Gerät (`filesDir/klassomat.json`).

## Funktionen

- **Gruppen:** Gruppen bilden (mit Misch-Animation), Kind auswählen (Zufallsauswahl ohne Wiederholung, optional fair), Reihenfolge ziehen, Gruppenpuzzle (Jigsaw-Methode), Gruppen vergrössern. Kinderliste (Anwesenheit) überall gleich; abwesende Kinder werden übersprungen.
- **Zeit:** eine Stoppuhr pro anwesendem Kind mit Rundenzeiten, als Karten oder Liste, Langdruck-Verschieben mit gespeicherter Reihenfolge, «Alle starten» / «Alle stoppen» / «Weiter» / «Zurücksetzen».
- **Zufall:** Glücksrad, Würfel (1–6), Zufallszahl, Bingo (Zahlen 1–90 oder eigene Wortliste) und Münzwurf.
- **Einstellungen:** mehrere Klassen, Kinder, Gruppierung (Stärke, Geschlechter-Modus, faire Auswahl), Darstellung (Hell/Dunkel/System, 8 Akzentfarben, Zeitansicht) und Sicherung (Backup als JSON, CSV-Export und -Import).
- Schweizer Schreibweise, Touch-Ziele ab 48 dp, Telefon und Tablet.

## Installation

Die aktuelle APK liegt unter [Releases](../../releases/latest):

- `klassomat-1.0.2.apk` (signiert, Paket `ch.klassomat.app`, Android 8.0+ / API 26+)

APK auf das Gerät kopieren und installieren (Installation aus unbekannten Quellen erlauben). Updates mit derselben Signatur sind möglich.

## Datenschutz

- Keine Internet-Berechtigung, keine Konten, keine Analyse, keine Werbung.
- Kinderdaten (Name, Geschlecht, Stärke, Partner, Ausschlüsse) werden nur lokal gespeichert.
- Backups und CSV-Dateien entstehen nur auf ausdrücklichen Befehl über die Android-Dateiauswahl.
- `android:allowBackup="false"`: keine automatische Cloud-Sicherung.

## Bauen

Voraussetzungen: JDK 17, Android SDK mit Plattform `android-37.2` und Build-Tools 37.0.0. Der Gradle-Wrapper ist enthalten, ein frischer Clone baut direkt mit `./gradlew`.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew lintDebug
./gradlew assembleRelease   # braucht keystore.properties (nicht im Repository)
```

Für eine signierte Release-APK legt man `keystore.properties` im Projektstamm an:

```properties
storeFile=keystore/klassomat.jks
storePassword=…
keyAlias=klassomat
keyPassword=…
```

## Tests

126 JVM-Tests (JUnit 4) decken Gruppierung, Datenmodell, Migration, Sitzungszustände, Zufallslogik, Stoppuhr, CSV und Speicherung ab:

```bash
./gradlew testDebugUnitTest
```

## Aufbau

| Pfad | Inhalt |
|---|---|
| `app/src/main/java/ch/klassomat/app/` | App-Code (29 Kotlin-Dateien: `Model`, `Grouping`, `Random`, `Stopwatch`, `Transfer`, `Store`, `State`, `RandomStates`, `Theme`, `Ui`, `Icons`, `RandomGlyphs`, `BackupIo`, `AppModel`, `App`, `MainActivity`, `Groups`, `GroupResult`, `GroupPlay`, `Time`, `Tools`, `Wheel`, `Dice`, `NumberTool`, `Bingo`, `CoinTool`, `CoinArt`, `Settings`, `SettingsBackup`) |
| `app/src/main/res/` | Ressourcen und App-Icons (WebP) |
| `app/src/test/` | JVM-Tests |
| `tools/` | Skript zum Erzeugen der App-Icons (helle und dunkle Fassung; braucht das Master-Bild `tools/icon-klassomat-light.webp`, es ist nicht im Repository) |
| `DOKUMENTATION.md` | Ausführliche Projekt-, Daten- und Prüfdokumentation |
| `CHANGELOG.md` | Änderungen pro Version |

## Fehler melden

Bitte ein [Issue](../../issues) mit Android-Version, Gerät und Schritten zum Nachstellen öffnen. Bitte keine echten Kinderdaten in Issues oder Screenshots schreiben.

## Lizenz

[MIT](LICENSE) © 2026 Moritz Keller
