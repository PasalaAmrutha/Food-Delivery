package com.projectfood.service;

import com.projectfood.entity.MenuItem;
import com.projectfood.entity.Restaurant;
import com.projectfood.repository.MenuItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemServiceImplTest {

    @Mock
    private MenuItemRepository repo;

    @InjectMocks
    private MenuItemServiceImpl service;

    private Restaurant restaurant;
    private MenuItem sample;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setCity("Hyd");

        sample = new MenuItem();
        sample.setId(10L);
        sample.setName("Pizza");
        sample.setDescription("Cheese Pizza");
        sample.setPrice(200.0);
        sample.setRestaurant(restaurant);
    }

    // -------------------- SAVE --------------------

    @Test
    void save_delegatesToRepo() {
        when(repo.save(any(MenuItem.class))).thenReturn(sample);

        MenuItem saved = service.save(sample);

        assertEquals("Pizza", saved.getName());
        verify(repo).save(sample);
    }

    // -------------------- LIST --------------------

    @Test
    void listAll_returnsAll() {
        when(repo.findAll()).thenReturn(List.of(sample));

        List<MenuItem> result = service.listAll();

        assertEquals(1, result.size());
        assertEquals("Pizza", result.get(0).getName());
    }

    @Test
    void listByRestaurant_returnsFiltered() {
        when(repo.findByRestaurant(restaurant)).thenReturn(List.of(sample));

        List<MenuItem> result = service.listByRestaurant(restaurant);

        assertEquals(1, result.size());
        assertEquals(restaurant, result.get(0).getRestaurant());
    }

    // -------------------- SEARCH --------------------

    @Test
    void search_blankReturnsAll() {
        when(repo.findAll()).thenReturn(List.of(sample));

        assertEquals(1, service.search(null).size());
        assertEquals(1, service.search("").size());
    }

    @Test
    void search_byNameSubstring() {
        when(repo.findByNameContainingIgnoreCase("pizza")).thenReturn(List.of(sample));

        List<MenuItem> result = service.search("pizza");

        assertEquals(1, result.size());
        assertEquals("Pizza", result.get(0).getName());
    }

    // -------------------- GET --------------------

    @Test
    void get_existingId_returnsMenuItem() {
        when(repo.findById(10L)).thenReturn(Optional.of(sample));

        Optional<MenuItem> found = service.get(10L);

        assertTrue(found.isPresent());
        assertEquals("Pizza", found.get().getName());
    }

    @Test
    void get_nonExistingId_returnsEmpty() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        Optional<MenuItem> found = service.get(99L);

        assertTrue(found.isEmpty());
    }

    // -------------------- UPDATE --------------------

    @Test
    void update_success_overwritesFields() {
        MenuItem incoming = new MenuItem();
        incoming.setName("Burger");
        incoming.setDescription("Veg Burger");
        incoming.setPrice(150.0);
        incoming.setRating(4.5);
        incoming.setImageUrl("burger.png");
        incoming.setRestaurant(restaurant);

        when(repo.findById(10L)).thenReturn(Optional.of(sample));
        when(repo.save(any(MenuItem.class))).thenAnswer(inv -> inv.getArgument(0));

        MenuItem updated = service.update(10L, incoming);

        assertEquals("Burger", updated.getName());
        assertEquals("Veg Burger", updated.getDescription());
        assertEquals(150.0, updated.getPrice());
        assertEquals(4.5, updated.getRating());
        assertEquals("burger.png", updated.getImageUrl());
    }

    @Test
    void update_nonExistingId_throwsException() {
        MenuItem incoming = new MenuItem();
        incoming.setName("Burger");

        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.update(99L, incoming));
    }

    // -------------------- DELETE --------------------

    @Test
    void delete_delegatesToRepo() {
        service.delete(5L);
        verify(repo).deleteById(5L);
    }

    // -------------------- EXISTS --------------------

    @Test
    void existsByNameForRestaurant_callsRepo() {
        when(repo.existsByNameIgnoreCaseAndRestaurant_Id("Pizza", 1L)).thenReturn(true);

        assertTrue(service.existsByNameForRestaurant("Pizza", 1L));
    }

    @Test
    void existsByNameForRestaurantExcludingId_callsRepo() {
        when(repo.existsByNameIgnoreCaseAndRestaurant_IdAndIdNot("Pizza", 1L, 10L)).thenReturn(false);

        assertFalse(service.existsByNameForRestaurantExcludingId("Pizza", 1L, 10L));
    }
}