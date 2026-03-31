package org.skypro.skyshop.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private StorageService storageService;

    @InjectMocks
    private SearchService searchService;

    @Test
    void search_ShouldReturnEmpty_WhenStorageReturnsNoSearchables() {
        when(storageService.getSearchable()).thenReturn(Collections.emptyList());
        Collection<SearchResult> result = searchService.search("test");
        assertTrue(result.isEmpty());
    }

    @Test
    void search_ShouldReturnMatches_WhenPatternMatchesSearchTerm() {
        Searchable product = mock(Searchable.class);
        when(product.getId()).thenReturn(UUID.randomUUID());
        when(product.getSearchTerm()).thenReturn("Java Programming Book");
        when(storageService.getSearchable()).thenReturn(List.of(product));
        Collection<SearchResult> result = searchService.search("Java");
        assertEquals(1, result.size());
        assertFalse(result.isEmpty());
    }
    @Test
    void search_ShouldReturnResult_WhenMatchFound() {
        Searchable match = mock(Searchable.class);
        when(match.getSearchTerm()).thenReturn("java course");
        when(match.getId()).thenReturn(UUID.randomUUID());
        lenient().when(match.getName()).thenReturn("ТОВАР");
        lenient().when(match.getContentType()).thenReturn("КОНТЕНТ");

        when(storageService.getSearchable()).thenReturn(List.of(match));

        Collection<SearchResult> result = searchService.search("java");

        assertEquals(1, result.size());
    }
}
