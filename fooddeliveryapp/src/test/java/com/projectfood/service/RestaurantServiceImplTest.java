package com.projectfood.service;

import com.projectfood.entity.Restaurant;
import com.projectfood.repository.RestaurantRepository;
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
class RestaurantServiceImplTest {

    @Mock
    private RestaurantRepository repo;

    @InjectMocks
    private RestaurantServiceImpl service;

    private Restaurant sample;

    @BeforeEach
    void setUp() {
        sample = new Restaurant();
        sample.setId(1L);
        sample.setName("Spice Hub");
        sample.setDescription("Tasty");
        sample.setCity("Hyderabad");
        sample.setLocation("Madhapur");
        sample.setRating(4.5);
        sample.setImageUrl("http://img");
    }

    // -------------------- SAVE --------------------

    @Test
    void save_success_whenNameUniqueInCity() {
        when(repo.findByCityIgnoreCaseAndNameIgnoreCase("Hyderabad", "Spice Hub"))
                .thenReturn(Collections.emptyList());
        when(repo.save(any(Restaurant.class))).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        Restaurant saved = service.save(sample);
        assertNotNull(saved.getId());
        verify(repo).save(sample);
    }

    @Test
    void save_fails_whenDuplicateNameInSameCity() {
        Restaurant existing = new Restaurant();
        existing.setName("Spice Hub");
        existing.setCity("Hyderabad");

        when(repo.findByCityIgnoreCaseAndNameIgnoreCase("Hyderabad", "Spice Hub"))
                .thenReturn(List.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.save(sample));

        assertEquals("Restaurant with this name already exists in Hyderabad", ex.getMessage());
        verify(repo, never()).save(any());
    }

    // -------------------- SEARCH --------------------

    @Test
    void search_blankReturnsAll() {
        List<Restaurant> all = List.of(sample);
        when(repo.findAll()).thenReturn(all);

        assertEquals(all, service.search(null));
        assertEquals(all, service.search(""));
    }

    @Test
    void search_byNameSubstring() {
        when(repo.findByNameContainingIgnoreCase("spice")).thenReturn(List.of(sample));
        List<Restaurant> result = service.search("spice");
        assertEquals(1, result.size());
        assertEquals("Spice Hub", result.get(0).getName());
    }

    // -------------------- LIST BY CITY --------------------

    @Test
    void listByCity_onlyCity() {
        when(repo.findByCityIgnoreCase("Hyderabad")).thenReturn(List.of(sample));
        List<Restaurant> result = service.listByCity("Hyderabad", null);
        assertEquals(1, result.size());
    }

    @Test
    void listByCity_cityAndQuery() {
        when(repo.findByCityIgnoreCaseAndNameContainingIgnoreCase("Hyderabad", "spice"))
                .thenReturn(List.of(sample));
        List<Restaurant> result = service.listByCity("Hyderabad", "spice");
        assertEquals(1, result.size());
    }

    // -------------------- UPDATE --------------------

    @Test
    void update_success_whenChangingNameInDifferentCity() {
        Restaurant toUpdate = new Restaurant();
        toUpdate.setName("New Name");
        toUpdate.setDescription("Desc");
        toUpdate.setCity("Bangalore");
        toUpdate.setLocation("Loc");
        toUpdate.setRating(3.0);
        toUpdate.setImageUrl("img");

        when(repo.findById(1L)).thenReturn(Optional.of(sample));
        when(repo.findByCityIgnoreCaseAndNameIgnoreCase("Bangalore", "New Name"))
                .thenReturn(Collections.emptyList());
        when(repo.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant updated = service.update(1L, toUpdate);
        assertEquals("New Name", updated.getName());
        assertEquals("Bangalore", updated.getCity());
    }

    @Test
    void update_fails_whenChangingToDuplicateInSameCity() {
        // given
        Restaurant existing = new Restaurant();
        existing.setId(1L);
        existing.setName("Dominos");
        existing.setDescription("desc");
        existing.setImageUrl("url");
        existing.setLocation("loc");
        existing.setCity("Kadapa");
        existing.setRating(4.0);

        Restaurant another = new Restaurant();
        another.setId(2L);
        another.setName("KFC");
        another.setDescription("desc2");
        another.setImageUrl("url2");
        another.setLocation("loc2");
        another.setCity("Kadapa");
        another.setRating(4.0);

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.findByCityIgnoreCaseAndNameIgnoreCase("Kadapa", "KFC"))
                .thenReturn(List.of(another));

        // when + then
        Restaurant updateAttempt = new Restaurant();
        updateAttempt.setName("KFC");
        updateAttempt.setDescription("newdesc");
        updateAttempt.setImageUrl("newurl");
        updateAttempt.setLocation("newloc");
        updateAttempt.setCity("Kadapa");
        updateAttempt.setRating(3.9);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(existing.getId(), updateAttempt));
    }

    @Test
    void update_success_whenKeepingSameNameAndCity() {
        Restaurant existing = new Restaurant();
        existing.setId(1L);
        existing.setName("Dominos");
        existing.setDescription("desc");
        existing.setImageUrl("url");
        existing.setLocation("loc");
        existing.setCity("Kadapa");
        existing.setRating(4.0);

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant updateAttempt = new Restaurant(); // NEW object, not same as existing
        updateAttempt.setName("Dominos");
        updateAttempt.setDescription("updated desc");
        updateAttempt.setImageUrl("updated url");
        updateAttempt.setLocation("updated loc");
        updateAttempt.setCity("Kadapa");
        updateAttempt.setRating(4.5);

        Restaurant updated = service.update(existing.getId(), updateAttempt);

        assertNotNull(updated);
        assertEquals("Dominos", updated.getName());
        assertEquals("Kadapa", updated.getCity());
        assertEquals("updated desc", updated.getDescription());
    }

    // -------------------- DELETE --------------------

    @Test
    void delete_delegatesToRepo() {
        service.delete(5L);
        verify(repo).deleteById(5L);
    }
}