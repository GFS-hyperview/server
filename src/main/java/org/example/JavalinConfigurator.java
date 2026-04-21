package org.example;

import io.javalin.config.JavalinConfig;

public class JavalinConfigurator {
    public static void configureJavalin(JavalinConfig config) {
        ServerController controller = new ServerController();
        config.routes.get("/todos", controller::showApp);
        config.routes.post("/todos/new", controller::addToDo);
        config.staticFiles.enableWebjars();
    }
}
