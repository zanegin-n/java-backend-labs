package ru.zanegin;

import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.zanegin.config.DatabaseConfig;
import ru.zanegin.controller.ArticleController;
import ru.zanegin.repository.ArticleRepository;
import ru.zanegin.repository.JdbcArticleRepository;
import ru.zanegin.service.ArticleService;
import ru.zanegin.service.EntityService;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        DatabaseConfig dbConfig = new DatabaseConfig();
        ArticleRepository repository = new JdbcArticleRepository(dbConfig.getDataSource());
        EntityService service = new ArticleService(repository);
        ArticleController controller = new ArticleController(service);

        Javalin app = Javalin.create();

        app.get("/articles", controller::getAll);
        app.get("/articles/{id}", controller::getById);
        app.get("/articles/search", controller::getByTitle);
        app.post("/articles", controller::create);
        app.put("/articles/{id}", controller::update);
        app.delete("/articles/{id}", controller::delete);

        int port = 7070;
        app.get("/", ctx -> ctx.result("API работает! Доступные endpoints: /articles"));
        app.start(port);
        log.info("Server started on http://localhost:{}", port);
    }
}