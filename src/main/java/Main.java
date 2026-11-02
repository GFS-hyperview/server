import io.javalin.Javalin;
import org.example.JavalinConfigurator;
import org.example.ClientRepresentation;

public class Main {
    public static Javalin createServer() {
        return Javalin.create(config -> {
            config.routes.before(ctx -> ctx.attribute(ClientRepresentation.CONTEXT_KEY,
                    ClientRepresentation.fromAccept(ctx.header("Accept"))));
            JavalinConfigurator.configureJavalin(config);
        });
    }

    public static void main(String[] args) {
        createServer().start(5050);
    }
}
