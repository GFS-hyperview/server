package org.example;

import io.javalin.http.Context;

import java.nio.charset.StandardCharsets;

public class ServerView {
    private static final String HTML = "text/html";
    private static final String HXML = "application/vnd.hyperview+xml";
    private static final String HXML_FRAGMENT = "application/vnd.hyperview_fragment+xml";
    TemplateRenderer renderer = new TemplateRenderer();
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
    private void setContentTypeAndSend(Context ctx, String responseType, String string) {
        ctx.contentType(responseType);
        ctx.result(string.getBytes(StandardCharsets.UTF_8));
    }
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
    void showToDo(Context ctx, ToDo todo, Boolean editing) {
        String responseType = responseType(ctx);
        setContentTypeAndSend(ctx, responseType, renderer.renderToDoToString(todo, editing, responseType));
    }
}
