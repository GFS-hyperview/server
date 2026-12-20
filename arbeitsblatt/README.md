# Arbeitsblatt: Ein Server für Browser und Handy-App

| Datei / Ordner | Inhalt |
|:---|:---|
| `arbeitsblatt.pdf` | Aufgabenblatt für die Schülerinnen und Schüler |
| `loesung.pdf` | Lösungsblatt mit dem Code zu jeder Aufgabe |
| `schuelerprojekt/` | Maven-Projekt als Ausgangspunkt (in IntelliJ oder VS Code öffnen) |
| `schuelerprojekt.zip` | dasselbe Projekt zum Verteilen |
| `loesung/` | Musterlösung: die vier Java-Dateien, die bearbeitet werden |
| `quelle/` | Markdown-Quelle des Arbeitsblatts, `build.sh` erzeugt das PDF |

Das Schülerprojekt entspricht dem Stand von Commit `137b16a`, zurückgesetzt um die
Teile, die laut Arbeitsblatt selbst geschrieben werden. Vorgegeben sind die
jte-Vorlagen, `pom.xml`, `Main.java` und das Laden der Vorlagen im
`TemplateRenderer`.

Die Tests in `src/test/java` werden auf dem Arbeitsblatt nicht erwähnt. Im Ausgangszustand
schlagen alle 6 fehl, mit der Musterlösung laufen alle durch.
Benötigt wird Java 25.

Abweichung von Commit `137b16a`: In `TemplateRenderer.renderToDoToString` wählt die
Musterlösung für HTML den Ordner `web/`. Im Commit steht dort `app/`, wodurch der
Browser beim Bearbeiten eines ToDos Hyperview-XML erhält.
