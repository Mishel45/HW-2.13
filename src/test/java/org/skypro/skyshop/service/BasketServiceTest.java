package org.skypro.skyshop.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @Mock
    private StorageService storageService;

    @Mock
    private ProductBasket productBasket;

    @InjectMocks
    private BasketService basketService;

    @Test
    void addProduct_ShouldThrowException_WhenProductDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(storageService.getProductById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchProductException.class, () -> basketService.addProduct(id));
        verify(productBasket, never()).addProduct(any(UUID.class));
    }

    @Test
    void addProduct_ShouldCallAddProductInBasket_WhenProductExists() {
        UUID id = UUID.randomUUID();
        Product mockProduct = mock(Product.class);
        when(storageService.getProductById(id)).thenReturn(Optional.of(mockProduct));
        basketService.addProduct(id);
        verify(productBasket, times(1)).addProduct(id);
    }

    @Test
    void getUserBasket_ShouldReturnEmptyBasket_WhenProductBasketIsEmpty() {
        when(productBasket.getBasket()).thenReturn(Collections.emptyMap());

        UserBasket result = basketService.getUserBasket();

        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getTotal());
    }

    @Test
    void getUserBasket_ShouldReturnFilledBasket_WhenItemsExist() {
        UUID id = UUID.randomUUID();
        Product mockProduct = mock(Product.class);
        //when(mockProduct.getName()).thenReturn("Тестовый товар");
        when(mockProduct.getPrice()).thenReturn(100);

        when(productBasket.getBasket()).thenReturn(Map.of(id, 2));
        lenient().when(storageService.getProductById(id)).thenReturn(Optional.of(mockProduct));

        UserBasket result = basketService.getUserBasket();

        assertFalse(result.getItems().isEmpty());
        assertEquals(1, result.getItems().size());
    }
}