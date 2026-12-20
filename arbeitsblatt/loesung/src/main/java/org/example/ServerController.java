package org.example;

import io.javalin.http.Context;

import static java.lang.IO.println;

public class ServerController {
    Model model = new Model();
    ServerView handler = new ServerView();

    void showApp(Context ctx) { handler.showApp(ctx, model.getUIState()); }
    void addToDo(Context ctx) {
        model.add(ctx.formParam("text_of_new_todo"));
        showApp(ctx);
    }
    void deleteToDo(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        model.delete(id);
        showApp(ctx);
    }
    void toggleStatus(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        model.toggle(id);
        showApp(ctx);
    }
    void clearCompletedToDos(Context ctx) {
        model.removeFinishedToDoItems();
        showApp(ctx);
    }
    void setFilter(Context ctx) {
        String filter = ctx.pathParam("filter");
        model.setFilter(filter);
        showApp(ctx);
    }
    void showEditForm(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        handler.showToDo(ctx, model.getToDoItem(id), true);
    }
    void showToDo(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        handler.showToDo(ctx, model.getToDoItem(id), false);
    }
    void updateTextOfTodo(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        String updatedText = ctx.formParam("updated_text_of_new_todo");
        model.updateText(id, updatedText);
        showApp(ctx);
    }
}
