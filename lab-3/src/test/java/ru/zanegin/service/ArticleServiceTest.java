package ru.zanegin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.zanegin.exception.EntityNotFoundException;
import ru.zanegin.model.Article;
import ru.zanegin.repository.ArticleRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository repository;

    private ArticleService service;

    // Константы — не создаём в setUp, они не меняются
    private static final Article EXISTING_ARTICLE = new Article(1, "Java Basics", 100);
    private static final Article ANOTHER_ARTICLE = new Article(2, "Advanced Java", 50);

    @BeforeEach
    void setUp() {
        service = new ArticleService(repository);
    }

    // ===== Тесты для save =====

    @Test
    void save_shouldReturnGeneratedId() {
        when(repository.save(any(Article.class))).thenReturn(1);

        int id = service.save("Java Basics", 100);

        assertEquals(1, id);
        verify(repository, times(1)).save(any(Article.class));
    }

    // ===== Тесты для findById =====

    @Test
    void findById_shouldReturnArticleWhenExists() {
        when(repository.findById(1)).thenReturn(Optional.of(EXISTING_ARTICLE));

        Article result = service.findById(1);

        assertEquals(EXISTING_ARTICLE, result);
        assertEquals("Java Basics", result.getTitle());
        assertEquals(100, result.getViews());
    }

    @Test
    void findById_shouldThrowExceptionWhenNotFound() {
        when(repository.findById(999)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> service.findById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(repository, never()).update(any());
    }

    // ===== Тесты для findByField =====

    @Test
    void findByField_shouldReturnArticleWhenExists() {
        when(repository.findByTitle("Java Basics")).thenReturn(Optional.of(EXISTING_ARTICLE));

        Article result = service.findByField("Java Basics");

        assertEquals(EXISTING_ARTICLE, result);
    }

    @Test
    void findByField_shouldThrowExceptionWhenNotFound() {
        when(repository.findByTitle("Nonexistent")).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> service.findByField("Nonexistent")
        );
    }

    // ===== Тесты для findAll =====

    @Test
    void findAll_shouldReturnAllArticles() {
        List<Article> articles = Arrays.asList(EXISTING_ARTICLE, ANOTHER_ARTICLE);
        when(repository.findAll()).thenReturn(articles);

        List<Article> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals("Java Basics", result.get(0).getTitle());
        assertEquals("Advanced Java", result.get(1).getTitle());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenNoArticles() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<Article> result = service.findAll();

        assertTrue(result.isEmpty());
    }

    // ===== Тесты для update =====

    @Test
    void update_shouldUpdateExistingArticle() {
        when(repository.findById(1)).thenReturn(Optional.of(EXISTING_ARTICLE));
        when(repository.update(any(Article.class))).thenReturn(true);

        Article toUpdate = new Article(1, "Updated Title", 200);
        assertDoesNotThrow(() -> service.update(toUpdate));

        verify(repository, times(1)).update(toUpdate);
    }

    @Test
    void update_shouldThrowExceptionWhenArticleNotFound() {
        when(repository.findById(999)).thenReturn(Optional.empty());

        Article toUpdate = new Article(999, "Title", 10);

        assertThrows(
                EntityNotFoundException.class,
                () -> service.update(toUpdate)
        );

        verify(repository, never()).update(any());
    }

    @Test
    void update_shouldThrowExceptionWhenIdIsNull() {
        Article toUpdate = new Article(null, "Title", 10);

        assertThrows(
                EntityNotFoundException.class,
                () -> service.update(toUpdate)
        );

        verify(repository, never()).update(any());
    }

    // ===== Тесты для deleteById =====

    @Test
    void deleteById_shouldDeleteExistingArticle() {
        when(repository.findById(1)).thenReturn(Optional.of(EXISTING_ARTICLE));
        doNothing().when(repository).deleteById(1);

        assertDoesNotThrow(() -> service.deleteById(1));

        verify(repository, times(1)).deleteById(1);
    }

    @Test
    void deleteById_shouldThrowExceptionWhenNotFound() {
        when(repository.findById(999)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> service.deleteById(999)
        );

        verify(repository, never()).deleteById(anyInt());
    }
}