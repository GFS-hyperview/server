---
title: "Ein Server für Browser und Handy-App – Lösungen"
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

Die Nummern der Abschnitte und Aufgaben entsprechen denen des Arbeitsblatts. Die vollständigen Dateien liegen im Ordner `loesung`.

# Ein Server, zwei Clients

## Aufgabe: Projekt starten

Nach dem Start von `Main.java` zeigt der Browser unter `http://localhost:5050/todos` die ToDo-App an.

## Aufgabe: Anfrage wie die Handy-App stellen

Die Antwort enthält den Header `Content-Type: text/html` und beginnt mit `<!DOCTYPE html>`. Der Server beachtet den Header `Accept` der Anfrage noch nicht.

# Die Klasse `ServerView`: Format bestimmen

## Aufgabe: Konstanten definieren

```java
private static final String HTML = "text/html";
private static final String HXML = "application/vnd.hyperview+xml";
private static final String HXML_FRAGMENT = "application/vnd.hyperview_fragment+xml";
```

\newpage

## Aufgabe: Methode `responseType` definieren

```java
private String responseType(Context ctx) {
    String accept = ctx.header("Accept");
    if (accept == null) {
        return HTML;
    }
    String result = HTML;
    return result;
}
```

## Aufgabe: Hyperview-Dokumente erkennen

```java
private String responseType(Context ctx) {
    String accept = ctx.header("Accept");
    if (accept == null) {
        return HTML;
    }
    String result = HTML;
    if (accept.contains(HXML)) {
        result = HXML;
    }
    return result;
}
```

## Aufgabe: Hyperview-Fragmente erkennen

```java
private String responseType(Context ctx) {
    String accept = ctx.header("Accept");
    if (accept == null) {
        return HTML;
    }
    if (accept.contains(HXML_FRAGMENT)) {
        return HXML_FRAGMENT;
    }
    String result = HTML;
    if (accept.contains(HXML)) {
        result = HXML;
    }
    return result;
}
```

Auch eine Lösung mit `if` und `else if` ist richtig. Die Reihenfolge der beiden Prüfungen spielt keine Rolle, weil keiner der beiden Namen im anderen enthalten ist.

## Aufgabe: Groß- und Kleinschreibung ignorieren

Die fertige Methode:

```java
private String responseType(Context ctx) {
    String accept = ctx.header("Accept");
    if (accept == null) {
        return HTML;
    }
    accept = accept.toLowerCase(java.util.Locale.ROOT);
    if (accept.contains(HXML_FRAGMENT)) {
        return HXML_FRAGMENT;
    }
    String result = HTML;
    if (accept.contains(HXML)) {
        result = HXML;
    }
    return result;
}
```

Die Umwandlung muss nach der Prüfung auf `null` stehen, sonst löst eine Anfrage ohne den Header `Accept` eine `NullPointerException` aus.

# Die Klasse `ServerView`: Format mitteilen

## Aufgabe: Methode `setContentTypeAndSend` erweitern

```java
private void setContentTypeAndSend(Context ctx, String responseType, String string) {
    ctx.contentType(responseType + "; charset=utf-8");
    ctx.result(string);
}
void showApp(Context ctx, UIState state) {
    String responseType = responseType(ctx);
    boolean partial = ctx.header("HX-Request") != null;
    String string = renderer.renderAppToString(state, partial);
    setContentTypeAndSend(ctx, responseType, string);
}
void showToDo(Context ctx, ToDo todo, Boolean editing) {
    String responseType = responseType(ctx);
    setContentTypeAndSend(ctx, responseType, renderer.renderToDoToString(todo, editing));
}
```

## Aufgabe: Header `Vary` setzen

```java
private void setContentTypeAndSend(Context ctx, String responseType, String string) {
    ctx.contentType(responseType + "; charset=utf-8");
    ctx.header("Vary", "Accept, HX-Request");
    ctx.result(string);
}
```

# Die Klasse `TemplateRenderer`: Vorlage auswählen

## Aufgabe: Vorlage für die App auswählen

```java
public String renderAppToString(UIState state, boolean partial, String responseType) {
    String folder = "app/";
    if (HTML.equals(responseType)) { folder = "web/"; }
    String template = folder + "mainPage.jte";
    if (partial) { template = folder + "app.jte"; }
    return renderToString(state, template);
}
```

## Aufgabe: Vorlage für ein einzelnes ToDo auswählen

```java
public String renderToDoToString(ToDo todo, boolean editing, String responseType) {
    if (HXML.equals(responseType)) { return renderDetailPageToString(todo, editing); }
    String folder = "app/";
    if (HTML.equals(responseType)) { folder = "web/"; }
    String template = folder + "toDo.jte";
    if (editing) { template = folder + "editingForm.jte"; }
    return renderToString(todo, template);
}
```

\newpage

## Aufgabe: Format an den `TemplateRenderer` übergeben

```java
void showApp(Context ctx, UIState state) {
    String responseType = responseType(ctx);
    boolean partial = ctx.header("HX-Request") != null;
    String string = renderer.renderAppToString(state, partial, responseType);
    setContentTypeAndSend(ctx, responseType, string);
}
void showToDo(Context ctx, ToDo todo, Boolean editing) {
    String responseType = responseType(ctx);
    setContentTypeAndSend(ctx, responseType, renderer.renderToDoToString(todo, editing, responseType));
}
```

Die Methode `showToDo` ist damit fertig.

# Dokument oder Fragment

## Aufgabe: Methode `showApp` erweitern

```java
void showApp(Context ctx, UIState state) {
    String responseType = responseType(ctx);
    boolean hyperview = !HTML.equals(responseType);
    boolean partial = ctx.header("HX-Request") != null;
    if (hyperview) {
        partial = HXML_FRAGMENT.equals(responseType);
    }
    String string = renderer.renderAppToString(state, partial, responseType);
    setContentTypeAndSend(ctx, responseType, string);
}
```

# Ein einzelnes ToDo abrufen

## Aufgabe: Methode `showToDo` im Controller definieren

```java
void showToDo(Context ctx) {
    int id = Integer.parseInt(ctx.pathParam("id"));
    handler.showToDo(ctx, model.getToDoItem(id), false);
}
```

## Aufgabe: Route hinzufügen

```java
config.routes.get("/todos/{id}", controller::showToDo);
```

## Aufgabe: Startadresse weiterleiten

```java
config.routes.get("/", ctx -> ctx.redirect("/todos"));
```

# Ergebnis überprüfen

## Aufgabe: Tests ausführen

Alle sechs Tests laufen ohne Fehler durch. Im Ausgangszustand des Projekts schlagen alle sechs fehl.

## Aufgabe: Im Browser testen

Die App verhält sich wie vor den Änderungen. Beim Klick auf den Text eines ToDos erscheint das Eingabefeld zum Bearbeiten. Erscheint an dieser Stelle kein Eingabefeld, verwendet `renderToDoToString` für HTML den Ordner `app/` statt `web/`.

## Aufgabe: Mit der Handy-App testen

Die App zeigt die ToDo-Liste an. Anlegen, Abhaken, Bearbeiten, Filtern und Löschen funktionieren. *Cancel* ersetzt das Bearbeitungsformular wieder durch das ToDo.

## Aufgabe: Ablauf beschreiben

Die Handy-App schickt eine POST-Anfrage an `/todos/new`. Der Header `Accept` enthält `application/vnd.hyperview_fragment+xml`.

1. Die Route leitet die Anfrage an `ServerController.addToDo` weiter. Die Methode fügt das ToDo zum Modell hinzu und ruft `showApp` des Controllers auf.
2. Der Controller ruft `ServerView.showApp` mit dem aktuellen `UIState` auf.
3. `responseType(ctx)` findet im Header `Accept` den Namen des Fragment-Formats. `responseType` hat den Wert `HXML_FRAGMENT`.
4. Das Format ist nicht `HTML`, also ist `hyperview` gleich `true`. Weil das Format `HXML_FRAGMENT` ist, erhält `partial` den Wert `true`.
5. `TemplateRenderer.renderAppToString` wählt den Ordner `app/` und wegen `partial` die Vorlage `app/app.jte`.
6. `setContentTypeAndSend` setzt die Header `Content-Type` und `Vary` und schickt den erzeugten Text als Antwort.

Die Handy-App ersetzt mit der Antwort das Element mit der Kennung `todoapp`.
