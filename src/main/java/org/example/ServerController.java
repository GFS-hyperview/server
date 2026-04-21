package org.example;

import io.javalin.http.Context;

public class ServerController {
    Model model = new Model();
    ServerView handler = new ServerView();

    void showApp(Context ctx) { handler.showApp(ctx, model.getUIState()); }
    void addToDo(Context ctx) {
        model.add(ctx.formParam("text_of_new_todo"));
        showApp(ctx);
    }
}
