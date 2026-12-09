package ru.zanegin.controller;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.zanegin.exception.EntityNotFoundException;
import ru.zanegin.model.Article;
import ru.zanegin.service.EntityService;

import java.util.List;
import java.util.Map;

public class ArticleController {
    private static final Logger log = LoggerFactory.getLogger(ArticleController.class);
    private final EntityService service;

    public ArticleController(EntityService service) {
        this.service = service;
    }

    public void getAll(Context ctx) {
        List<Article> articles = service.findAll();
        ctx.json(articles);
    }

    public void getById(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            Article article = service.findById(id);
            ctx.json(article);
        } catch (EntityNotFoundException e) {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        }
    }

    public void getByTitle(Context ctx) {
        String title = ctx.queryParam("title");
        if (title == null || title.isBlank()) {
            ctx.status(400).json(Map.of("error", "Параметр title обязателен"));
            return;
        }
        try {
            Article article = service.findByField(title);
            ctx.json(article);
        } catch (EntityNotFoundException e) {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        }
    }

    public void create(Context ctx) {
        try {
            Map body = ctx.bodyAsClass(Map.class);
            String title = (String) body.get("title");
            int views = body.get("views") != null ? ((Number) body.get("views")).intValue() : 0;

            if (title == null || title.isBlank()) {
                ctx.status(400).json(Map.of("error", "Поле title обязательно"));
                return;
            }

            int id = service.save(title, views);
            ctx.status(201).json(Map.of("id", id));
        } catch (Exception e) {
            log.error("Error creating article", e);
            ctx.status(400).json(Map.of("error", "Некорректные данные"));
        }
    }

    public void update(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            Map body = ctx.bodyAsClass(Map.class);
            String title = (String) body.get("title");
            int views = body.get("views") != null ? ((Number) body.get("views")).intValue() : 0;

            Article article = new Article(id, title, views);
            service.update(article);
            ctx.json(Map.of("message", "Обновлено"));
        } catch (EntityNotFoundException e) {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating article", e);
            ctx.status(400).json(Map.of("error", "Некорректные данные"));
        }
    }

    public void delete(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            service.deleteById(id);
            ctx.json(Map.of("message", "Удалено"));
        } catch (EntityNotFoundException e) {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        }
    }
}