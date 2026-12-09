package ru.zanegin.service;

import ru.zanegin.model.Article;
import java.util.List;

public interface EntityService {
    int save(String title, int views);
    Article findById(int id);
    Article findByField(String title);
    List<Article> findAll();
    void update(Article entity);
    void deleteById(int id);
}