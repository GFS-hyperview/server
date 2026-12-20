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
geometry: [left=3.2cm, right=3.2cm, top=3cm, bottom=4.2cm, footskip=1.6cm]
colorlinks: true
---

\thispagestyle{plain}

# Ein Server, zwei Clients

Der ToDo-Server liefert bisher nur HTML. Das genügt für den Browser. Die Handy-App arbeitet aber mit *Hyperview* und versteht kein HTML, sondern XML im Hyperview-Format (kurz *HXML*).

In diesem Arbeitsblatt erweiterst du den Server so, dass er beide Clients unter denselben Adressen bedient. Dafür verwendest du zwei HTTP-Header:

- Mit dem Header `Accept` teilt der Client in seiner Anfrage mit, welche Formate er versteht.
- Mit dem Header `Content-Type` teilt der Server in seiner Antwort mit, welches Format er schickt.

Der Server unterscheidet drei Formate:

| Format | Client | Inhalt der Antwort |
|:----------------------------------------------|:--------|:-------------------------|
| `text/html` | Browser | HTML |
| `application/vnd.hyperview+xml` | App | vollständiger Bildschirm (`<doc>`) |
| `application/vnd.hyperview_fragment+xml` | App | Ausschnitt eines Bildschirms, zum Beispiel `<view>` |

Folgendes ist im Projekt bereits vorbereitet:

- Im Ordner `src/main/jte/app` liegen die Vorlagen für Hyperview. Die Vorlagen für den Browser liegen wie bisher in `src/main/jte/web`.
- Die Klasse `TemplateRenderer` kann Vorlagen aus beiden Ordnern laden.
- In `src/test/java` liegen Tests, mit denen du am Ende dein Ergebnis überprüfst.

Die Stellen, an denen du arbeitest, sind im Code mit `TODO` und der Nummer der Aufgabe markiert.

## Aufgabe: Projekt starten

Öffne den Ordner `schuelerprojekt` in IntelliJ oder VS Code und starte `Main.java`. Öffne im Browser die Adresse `http://localhost:5050/todos` und lege ein ToDo an.

## Aufgabe: Anfrage wie die Handy-App stellen

Mit dem Programm `curl` kannst du im Terminal Anfragen an den Server schicken. Mit `-H` legst du einen Header der Anfrage fest. Mit `-i` zeigt `curl` auch die Header der Antwort an.

Stelle die folgende Anfrage und vergleiche die Antwort mit der Ausgabe unten.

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

Der Client verlangt Hyperview, der Server antwortet trotzdem mit HTML. Die Handy-App kann diese Antwort nicht anzeigen.

\hinweis{} Schreibe in der PowerShell von Windows `curl.exe` statt `curl`.

\hinweis{} Starte den Server nach jeder Änderung am Code neu. Dabei gehen die angelegten ToDos verloren.

# Die Klasse `ServerView`: Format bestimmen

Die Klasse `ServerView` schickt die Antworten an den Client. Sie soll zuerst herausfinden, welches Format der Client erwartet.

## Aufgabe: Konstanten definieren

Definiere in der Klasse `ServerView` drei private statische Konstanten vom Typ `String`:

| Konstante | Wert |
|:----------|:-----|
| `HTML` | `"text/html"` |
| `HXML` | `"application/vnd.hyperview+xml"` |
| `HXML_FRAGMENT` | `"application/vnd.hyperview_fragment+xml"` |

## Aufgabe: Methode `responseType` definieren

Implementiere die private Methode `String responseType(Context ctx)`. Sie liest den Header `Accept` der Anfrage und gibt das Format der Antwort zurück.

In dieser Aufgabe gibt die Methode immer `HTML` zurück. Wenn die Anfrage keinen Header `Accept` enthält, soll sie sofort `HTML` zurückgeben. Ergänze dafür den folgenden Code und füge ihn in der Klasse ein.

```java
private String responseType(Context ctx) {
    String accept = ctx.header(...);
    if (accept == null) {
        ...
    }
    String result = HTML;
    return result;
}
```

\hinweis{} Die Methode `ctx.header` gibt `null` zurück, wenn die Anfrage den Header nicht enthält.

## Aufgabe: Hyperview-Dokumente erkennen

Erweitere die Methode `responseType`. Wenn der Header `Accept` den Wert der Konstante `HXML` enthält, soll sie `HXML` zurückgeben.

Ein Client darf im Header `Accept` mehrere Formate aufzählen. Die Handy-App schickt zum Beispiel:

```default
Accept: application/xml, application/vnd.hyperview+xml
```

\hinweis{} Nutze deshalb die Methode `contains` der Klasse `String` und nicht `equals`.

## Aufgabe: Hyperview-Fragmente erkennen

Erweitere die Methode `responseType`. Wenn der Header `Accept` den Wert der Konstante `HXML_FRAGMENT` enthält, soll sie `HXML_FRAGMENT` zurückgeben.

## Aufgabe: Groß- und Kleinschreibung ignorieren

Bei den Namen der Formate spielt die Groß- und Kleinschreibung keine Rolle. Wandle den Wert des Headers deshalb in Kleinbuchstaben um, bevor du ihn untersuchst.

```java
accept = accept.toLowerCase(java.util.Locale.ROOT);
```

Die Methode soll jetzt folgende Ergebnisse liefern:

| Header `Accept` der Anfrage | Rückgabe |
|:------------------------------------------------------------|:---------------|
| *fehlt* | `HTML` |
| `text/html,application/xhtml+xml,*/*;q=0.8` | `HTML` |
| `*/*` | `HTML` |
| `application/xml, application/vnd.hyperview+xml` | `HXML` |
| `APPLICATION/VND.HYPERVIEW+XML` | `HXML` |
| `application/xml, application/vnd.hyperview_fragment+xml` | `HXML_FRAGMENT` |

Die Methode wird noch nicht aufgerufen. Du überprüfst sie im nächsten Abschnitt.

# Die Klasse `ServerView`: Format mitteilen

## Aufgabe: Methode `setContentTypeAndSend` erweitern

Die Methode `setContentTypeAndSend` setzt den Header `Content-Type` bisher immer auf `text/html`. Erweitere sie um den Parameter `String responseType` und setze den Header auf den Wert dieses Parameters, ergänzt um die Zeichenkodierung.

```java
private void setContentTypeAndSend(Context ctx, String responseType, String string) {
    ctx.contentType(... + "; charset=utf-8");
    ctx.result(string);
}
```

Passe anschließend die Methoden `showApp` und `showToDo` an. Beide bestimmen zuerst mit `responseType(ctx)` das Format und übergeben es an `setContentTypeAndSend`.

Starte den Server neu und stelle die Anfrage aus Aufgabe 1.2 noch einmal.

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

Der Header `Content-Type` passt jetzt zur Anfrage. Der Inhalt ist aber noch HTML. Das änderst du in Abschnitt 4.

Ohne den Header `Accept` für Hyperview antwortet der Server weiterhin mit HTML.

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

Dieselbe Adresse liefert jetzt je nach Anfrage unterschiedliche Antworten. Zwischenspeicher (Caches) müssen das wissen, damit sie dem Browser keine Antwort ausliefern, die für die Handy-App bestimmt war. Der Server nennt dafür im Header `Vary` die Header der Anfrage, von denen die Antwort abhängt.

Setze in der Methode `setContentTypeAndSend` den Header `Vary` auf den Wert `Accept, HX-Request`.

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

Die Klasse `TemplateRenderer` erzeugt aus einer Vorlage den Text der Antwort. Die Vorlagen liegen in zwei Ordnern mit denselben Dateinamen:

| Vorlage | Inhalt |
|:--------|:-------|
| `mainPage.jte` | vollständige Seite beziehungsweise vollständiger Bildschirm |
| `app.jte` | die ToDo-Liste mit Eingabefeld und Filtern |
| `toDo.jte` | ein einzelnes ToDo |
| `editingForm.jte` | das Formular zum Bearbeiten eines ToDos |

Der Ordner `web/` enthält die Vorlagen für den Browser, der Ordner `app/` die Vorlagen für Hyperview.

## Aufgabe: Vorlage für die App auswählen

Die Methode `String renderAppToString(UIState state, boolean partial, String responseType)` verwendet bisher immer die Vorlagen aus dem Ordner `web/`. Ändere sie so, dass sie nur für das Format `HTML` den Ordner `web/` verwendet und sonst den Ordner `app/`.

```java
public String renderAppToString(UIState state, boolean partial, String responseType) {
    String folder = "app/";
    if (...) { folder = ...; }
    String template = folder + "mainPage.jte";
    if (partial) { template = ...; }
    return renderToString(state, template);
}
```

\hinweis{} Vergleiche Zeichenketten mit `equals` und nicht mit `==`.

## Aufgabe: Vorlage für ein einzelnes ToDo auswählen

Ändere die Methode `String renderToDoToString(ToDo todo, boolean editing, String responseType)`.

- Für das Format `HXML` erwartet die Handy-App einen vollständigen Bildschirm. Gib in diesem Fall das Ergebnis der Methode `renderDetailPageToString` zurück.
- Wähle sonst den Ordner wie in Aufgabe 4.1 und verwende darin die Vorlage `toDo.jte` oder, wenn `editing` den Wert `true` hat, die Vorlage `editingForm.jte`.

\hinweis{} Die Methode `renderDetailPageToString` der Klasse `TemplateRenderer` ist bereits vorhanden.

## Aufgabe: Format an den `TemplateRenderer` übergeben

Die Klasse `ServerView` ruft bisher die Methoden mit zwei Parametern auf. Diese erzeugen immer HTML. Ändere die Methoden `showApp` und `showToDo` der Klasse `ServerView` so, dass sie die Methoden mit drei Parametern aufrufen und das Format übergeben.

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

Header und Inhalt passen jetzt zusammen.

# Dokument oder Fragment

Beim ersten Aufruf lädt ein Client die vollständige Seite. Danach tauscht er nur noch einen Teil der Seite aus, zum Beispiel wenn ein ToDo hinzukommt. Der Server muss deshalb wissen, ob er die vollständige Seite oder nur einen Ausschnitt schicken soll. Das steuert die Variable `partial` in der Methode `showApp`.

Die beiden Clients zeigen auf unterschiedliche Weise an, dass sie nur einen Ausschnitt erwarten:

| Client | Kennzeichen für einen Ausschnitt |
|:-------|:---------------------------------|
| Browser (htmx) | Die Anfrage enthält den Header `HX-Request`. |
| Handy-App (Hyperview) | Der Header `Accept` enthält das Format `HXML_FRAGMENT`. |

## Aufgabe: Methode `showApp` erweitern

Erweitere die Methode `showApp` der Klasse `ServerView`. Für den Browser bleibt die bisherige Regel erhalten. Für Hyperview soll `partial` genau dann `true` sein, wenn das Format `HXML_FRAGMENT` ist.

```java
void showApp(Context ctx, UIState state) {
    String responseType = responseType(ctx);
    boolean hyperview = ...;
    boolean partial = ctx.header("HX-Request") != null;
    if (hyperview) {
        partial = ...;
    }
    String string = renderer.renderAppToString(state, partial, responseType);
    setContentTypeAndSend(ctx, responseType, string);
}
```

Lege zur Kontrolle ein ToDo so an, wie es die Handy-App tut. Mit `-d` schickt `curl` eine POST-Anfrage mit Formulardaten.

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

Die Antwort beginnt mit `<view>` und nicht mit `<doc>`.

\hinweis{} Die Anfrage ist eine Hyperview-Anfrage, wenn das Format nicht `HTML` ist.

# Ein einzelnes ToDo abrufen

Im Bearbeitungsformular der Handy-App gibt es die Schaltfläche *Cancel*. Sie ruft die Adresse `/todos/{id}` auf, um das Formular wieder durch das unveränderte ToDo zu ersetzen. Diese Adresse kennt der Server noch nicht.

## Aufgabe: Methode `showToDo` im Controller definieren

Implementiere in der Klasse `ServerController` die Methode `void showToDo(Context ctx)`. Sie liest die Nummer des ToDos aus der Adresse und zeigt das ToDo an, ohne dass es bearbeitet wird.

\hinweis{} Orientiere dich an der Methode `showEditForm` der Klasse `ServerController`.

## Aufgabe: Route hinzufügen

Füge in der Klasse `JavalinConfigurator` eine Route hinzu, die GET-Anfragen an `/todos/{id}` an die Methode `showToDo` des Controllers weiterleitet.

Lege zuerst wie in Aufgabe 5.1 ein ToDo an und rufe es dann ab.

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

In der Handy-App wird nur die Adresse des Servers eingetragen, also `/`. Füge in der Klasse `JavalinConfigurator` eine Route hinzu, die GET-Anfragen an `/` auf `/todos` weiterleitet.

```java
config.routes.get("/", ctx -> ctx.redirect(...));
```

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

# Ergebnis überprüfen

## Aufgabe: Tests ausführen

Führe die Tests im Ordner `src/test/java` aus, entweder in der Entwicklungsumgebung oder im Terminal mit dem folgenden Befehl.

```bash
mvn test
```

```default
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Aufgabe: Im Browser testen

Öffne `http://localhost:5050/todos` im Browser. Lege ToDos an, hake sie ab, bearbeite den Text mit einem Klick auf das ToDo, wechsle die Filter und lösche ToDos. Alles muss so funktionieren wie vor deinen Änderungen.

## Aufgabe: Mit der Handy-App testen

Trage in der Handy-App die Adresse deines Servers ein und führe dieselben Schritte wie im Browser durch. Brich zusätzlich das Bearbeiten eines ToDos mit *Cancel* ab.

\hinweis{} Handy und Rechner müssen sich im selben Netzwerk befinden. Verwende statt `localhost` die IP-Adresse deines Rechners.

## Aufgabe: Ablauf beschreiben

Die Handy-App legt ein neues ToDo an. Beschreibe in Stichpunkten den Weg der Anfrage durch den Server. Nenne dabei die beteiligten Methoden der Klassen `ServerController`, `ServerView` und `TemplateRenderer` und gib an, welchen Wert `responseType` und `partial` haben.
