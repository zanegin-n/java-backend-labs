package ru.zanegin.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.zanegin.exception.EntityNotFoundException;
import ru.zanegin.model.Article;
import ru.zanegin.repository.ArticleRepository;

import java.util.List;
import java.util.Optional;

public class ArticleService implements EntityService {
    private static final Logger log = LoggerFactory.getLogger(ArticleService.class);
    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String title, int views) {
        log.info("Saving article with title='{}', views={}", title, views);
        Article article = new Article(null, title, views);
        int id = repository.save(article);
        log.info("Article saved with id={}", id);
        return id;
    }

    @Override
    public Article findById(int id) {
        log.info("Finding article by id={}", id);
        Optional<Article> article = repository.findById(id);
        if (article.isEmpty()) {
            log.warn("Article with id={} not found", id);
            throw new EntityNotFoundException("Статья с id=" + id + " не найдена");
        }
        return article.get();
    }

    @Override
    public Article findByField(String title) {
        log.info("Finding article by title='{}'", title);
        Optional<Article> article = repository.findByTitle(title);
        if (article.isEmpty()) {
            log.warn("Article with title='{}' not found", title);
            throw new EntityNotFoundException("Статья с title='" + title + "' не найдена");
        }
        return article.get();
    }

    @Override
    public List<Article> findAll() {
        log.info("Finding all articles");
        return repository.findAll();
    }

    @Override
    public void update(Article entity) {
        log.info("Updating article with id={}", entity.getId());
        if (entity.getId() == null) {
            throw new EntityNotFoundException("Нельзя обновить статью без id");
        }
        if (repository.findById(entity.getId()).isEmpty()) {
            log.warn("Article with id={} not found for update", entity.getId());
            throw new EntityNotFoundException("Статья с id=" + entity.getId() + " не найдена");
        }
        boolean updated = repository.update(entity);
        if (!updated) {
            throw new EntityNotFoundException("Не удалось обновить статью с id=" + entity.getId());
        }
        log.info("Article with id={} updated successfully", entity.getId());
    }

    @Override
    public void deleteById(int id) {
        log.info("Deleting article with id={}", id);
        if (repository.findById(id).isEmpty()) {
            log.warn("Article with id={} not found for deletion", id);
            throw new EntityNotFoundException("Статья с id=" + id + " не найдена");
        }
        repository.deleteById(id);
        log.info("Article with id={} deleted successfully", id);
    }
}