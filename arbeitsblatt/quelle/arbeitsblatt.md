---
title: "Ein Server für Browser und Handy-App"
lang: de
documentclass: scrartcl
classoption: [a4paper, 11pt]
numbersections: true
mainfont: "Latin Modern Roman"
sansfont: "Latin Modern Sans"
monofont: "MonaspaceArgon"
monofontoptions: ["Path=fonts/", "Extension=.otf", "UprightFont=*-Regular", "BoldFont=*-SemiBold", "ItalicFont=*-Italic", "Scale=0.82"]
geometry: [left=3.2cm, right=3.2cm, top=3cm, bottom=3.2cm, footskip=1.4cm]
colorlinks: true
---

\thispagestyle{plain}

# Ein Server, zwei Clients

Der ToDo-Server liefert bisher nur HTML für den Browser. Die Handy-App arbeitet mit *Hyperview* und erwartet XML. In diesem Arbeitsblatt erweiterst du den Server so, dass er beide Clients bedient.

Der Client nennt im Header `Accept` seiner Anfrage die Formate, die er versteht. Der Server nennt im Header `Content-Type` seiner Antwort das Format, das er schickt.

| Format | Client | Inhalt der Antwort |
|:----------------------------------------------|:--------|:-------------------------|
| `text/html` | Browser | HTML |
| `application/vnd.hyperview+xml` | App | vollständiger Bildschirm (`<doc>`) |
| `application/vnd.hyperview_fragment+xml` | App | Ausschnitt eines Bildschirms, zum Beispiel `<view>` |

Die Vorlagen für Hyperview liegen bereits im Ordner `src/main/jte/app`.

## Aufgabe: Projekt starten

Öffne den Ordner `schuelerprojekt` und starte `Main.java`. Öffne im Browser `http://localhost:5050/todos`.

## Aufgabe: Anfrage wie die Handy-App stellen

Stelle im Terminal die folgende Anfrage. `-H` legt einen Header der Anfrage fest, `-i` zeigt die Header der Antwort an.

```bash
curl -i -H "Accept: application/vnd.hyperview+xml" http://localhost:5050/todos
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:25 GMT
Content-Type: text/html
Content-Length: 1392

<!DOCTYPE html>
<html lang="en">
...
```

Der Server antwortet mit HTML, obwohl der Client Hyperview verlangt.

\hinweis{} Schreibe in der PowerShell von Windows `curl.exe` statt `curl`.

# Die Klasse `ServerView`: Format bestimmen

## Aufgabe: Konstanten definieren

Definiere in der Klasse `ServerView` drei private statische Konstanten vom Typ `String`.

| Konstante | Wert |
|:----------|:-----|
| `HTML` | `"text/html"` |
| `HXML` | `"application/vnd.hyperview+xml"` |
| `HXML_FRAGMENT` | `"application/vnd.hyperview_fragment+xml"` |

## Aufgabe: Methode `responseType` definieren

Implementiere die private Methode `String responseType(Context ctx)`. Sie gibt `HTML` zurück.

## Aufgabe: Hyperview-Dokumente erkennen

Erweitere die Methode `responseType`. Sie gibt `HXML` zurück, wenn der Header `Accept` der Anfrage den Wert von `HXML` enthält.

Der Header kann mehrere Formate aufzählen oder fehlen. Fehlt er, gibt die Methode `HTML` zurück.

\hinweis{} Nutze `ctx.header("Accept")`. Die Methode gibt `null` zurück, wenn der Header fehlt. Nutze außerdem die Methode `contains` der Klasse `String`.

## Aufgabe: Hyperview-Fragmente erkennen

Erweitere die Methode `responseType`. Sie gibt `HXML_FRAGMENT` zurück, wenn der Header `Accept` den Wert von `HXML_FRAGMENT` enthält.

## Aufgabe: Groß- und Kleinschreibung ignorieren

Wandle den Wert des Headers in Kleinbuchstaben um, bevor du ihn untersuchst.

| Header `Accept` der Anfrage | Rückgabe |
|:------------------------------------------------------------|:---------------|
| *fehlt* | `HTML` |
| `text/html,application/xhtml+xml,*/*;q=0.8` | `HTML` |
| `*/*` | `HTML` |
| `application/xml, application/vnd.hyperview+xml` | `HXML` |
| `APPLICATION/VND.HYPERVIEW+XML` | `HXML` |
| `application/xml, application/vnd.hyperview_fragment+xml` | `HXML_FRAGMENT` |

\hinweis{} Nutze die Methode `toLowerCase` der Klasse `String`.

# Die Klasse `ServerView`: Format mitteilen

## Aufgabe: Methode `setContentTypeAndSend` erweitern

Ergänze die Methode `setContentTypeAndSend` um den Parameter `String responseType` an zweiter Stelle. Sie setzt den Header `Content-Type` auf diesen Wert, gefolgt von `"; charset=utf-8"`.

Bestimme in den Methoden `showApp` und `showToDo` das Format mit `responseType` und übergib es.

```bash
curl -i -H "Accept: application/vnd.hyperview+xml" http://localhost:5050/todos
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:35 GMT
Content-Type: application/vnd.hyperview+xml; charset=utf-8
Content-Length: 1392

<!DOCTYPE html>
<html lang="en">
...
```

Der Inhalt ist noch HTML. Das änderst du in Abschnitt 4.

```bash
curl -i http://localhost:5050/todos
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:36 GMT
Content-Type: text/html;charset=utf-8
Content-Length: 1392
...
```

## Aufgabe: Header `Vary` setzen

Die Antwort hängt jetzt von Headern der Anfrage ab. Der Header `Vary` teilt das Zwischenspeichern (Caches) mit.

Setze in der Methode `setContentTypeAndSend` den Header `Vary` auf `Accept, HX-Request`.

```bash
curl -i http://localhost:5050/todos
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:36 GMT
Content-Type: text/html;charset=utf-8
Vary: Accept, HX-Request
Content-Length: 1392
...
```

\hinweis{} Nutze die Methode `ctx.header(String name, String value)`.

# Die Klasse `TemplateRenderer`: Vorlage auswählen

Die Vorlagen für den Browser liegen im Ordner `web/`, die Vorlagen für Hyperview im Ordner `app/`. Die Dateinamen sind in beiden Ordnern gleich.

| Vorlage | Inhalt |
|:--------|:-------|
| `mainPage.jte` | vollständige Seite beziehungsweise vollständiger Bildschirm |
| `app.jte` | die ToDo-Liste mit Eingabefeld und Filtern |
| `toDo.jte` | ein einzelnes ToDo |
| `editingForm.jte` | das Formular zum Bearbeiten eines ToDos |

## Aufgabe: Vorlage für die App auswählen

Ändere die Methode `renderAppToString` mit drei Parametern. Sie verwendet für das Format `HTML` den Ordner `web/` und sonst den Ordner `app/`.

\hinweis{} Vergleiche Zeichenketten mit `equals`.

## Aufgabe: Vorlage für ein einzelnes ToDo auswählen

Ändere die Methode `renderToDoToString` mit drei Parametern.

- Für das Format `HXML` gibt sie das Ergebnis von `renderDetailPageToString` zurück.
- Sonst wählt sie den Ordner wie in Aufgabe 4.1.

\hinweis{} Die Methode `renderDetailPageToString` der Klasse `TemplateRenderer` ist bereits vorhanden.

## Aufgabe: Format an den `TemplateRenderer` übergeben

Rufe in den Methoden `showApp` und `showToDo` der Klasse `ServerView` die Methoden des `TemplateRenderer` mit drei Parametern auf und übergib das Format.

```bash
curl -i -H "Accept: application/vnd.hyperview+xml" http://localhost:5050/todos
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:35 GMT
Content-Type: application/vnd.hyperview+xml; charset=utf-8
Vary: Accept, HX-Request
Content-Length: 2552

<doc xmlns="https://hyperview.org/hyperview">
    <screen id="todos">
        <styles>
...
```

# Dokument oder Fragment

Ein Client lädt zuerst die vollständige Seite und tauscht danach nur noch Ausschnitte aus. In der Methode `showApp` legt die Variable `partial` fest, ob der Server nur einen Ausschnitt schickt.

| Client | Kennzeichen für einen Ausschnitt |
|:-------|:---------------------------------|
| Browser | Die Anfrage enthält den Header `HX-Request`. |
| App | Das Format ist `HXML_FRAGMENT`. |

## Aufgabe: Methode `showApp` erweitern

Erweitere die Methode `showApp` der Klasse `ServerView`. Für das Format `HTML` bleibt die bisherige Regel erhalten. Für die beiden anderen Formate ist `partial` genau dann `true`, wenn das Format `HXML_FRAGMENT` ist.

Mit `-d` schickt `curl` eine POST-Anfrage mit Formulardaten.

```bash
curl -i -H "Accept: application/vnd.hyperview_fragment+xml" -d "text_of_new_todo=Mathe lernen" http://localhost:5050/todos/new
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:36 GMT
Content-Type: application/vnd.hyperview_fragment+xml; charset=utf-8
Vary: Accept, HX-Request
Content-Length: 1878

<view xmlns="https://hyperview.org/hyperview" id="todoapp">
    <text style="Heading">todos</text>
...
```

# Ein einzelnes ToDo abrufen

Die Schaltfläche *Cancel* im Bearbeitungsformular der App ruft die Adresse `/todos/{id}` auf. Diese Adresse kennt der Server noch nicht.

## Aufgabe: Methode `showToDo` im Controller definieren

Implementiere in der Klasse `ServerController` die Methode `void showToDo(Context ctx)`. Sie zeigt das ToDo an, ohne dass es bearbeitet wird.

\hinweis{} Orientiere dich an der Methode `showEditForm` der Klasse `ServerController`.

## Aufgabe: Route hinzufügen

Füge in der Klasse `JavalinConfigurator` eine Route für GET-Anfragen an `/todos/{id}` hinzu. Sie ruft die Methode `showToDo` des Controllers auf.

Lege zuerst wie in Aufgabe 5.1 ein ToDo an.

```bash
curl -i -H "Accept: application/vnd.hyperview_fragment+xml" http://localhost:5050/todos/1
```

```default
HTTP/1.1 200 OK
Date: Sun, 20 Dec 2026 20:21:36 GMT
Content-Type: application/vnd.hyperview_fragment+xml; charset=utf-8
Vary: Accept, HX-Request
Content-Length: 439

<view xmlns="https://hyperview.org/hyperview" id="todo1" style="Row">
...
```

## Aufgabe: Startadresse weiterleiten

Füge in der Klasse `JavalinConfigurator` eine Route hinzu, die GET-Anfragen an `/` auf `/todos` weiterleitet.

```bash
curl -i http://localhost:5050/
```

```default
HTTP/1.1 302 Found
Date: Sun, 20 Dec 2026 20:21:37 GMT
Content-Type: text/plain
Location: /todos
Content-Length: 10

Redirected
```

\hinweis{} Nutze die Methode `ctx.redirect`.

# Ergebnis überprüfen

## Aufgabe: Im Browser testen

Öffne `http://localhost:5050/todos`. Lege ToDos an, hake sie ab, bearbeite sie, wechsle die Filter und lösche ToDos.

## Aufgabe: Mit der Handy-App testen

Trage in der Handy-App die Adresse deines Servers ein und führe dieselben Schritte durch. Brich das Bearbeiten eines ToDos mit *Cancel* ab.

\hinweis{} Handy und Rechner müssen im selben Netzwerk sein. Verwende statt `localhost` die IP-Adresse deines Rechners.
