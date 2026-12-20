import io.javalin.Javalin;
import org.example.JavalinConfigurator;


public static Javalin createServer() {
    return Javalin.create(config -> {
        JavalinConfigurator.configureJavalin(config);
    });
}

public static void main() {
    createServer().start(5050);
}
