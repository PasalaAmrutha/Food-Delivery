package com.projectfood.controller;



import com.projectfood.entity.Restaurant;
import com.projectfood.service.RestaurantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantRestController {

    private final RestaurantService service;

    public RestaurantRestController(RestaurantService service) {
        this.service = service;
    }

    @PostMapping
    public Restaurant create(@RequestBody Restaurant r) {
        return service.save(r);
    }

    @GetMapping
    public List<Restaurant> getAll() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public Restaurant getById(@PathVariable Long id) {
        return service.get(id).orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    @PutMapping("/{id}")
    public Restaurant update(@PathVariable Long id, @RequestBody Restaurant r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @GetMapping("/city/{city}")
    public List<Restaurant> listByCity(@PathVariable String city,
                                       @RequestParam(value = "q", required = false) String q) {
        return service.listByCity(city, q);
    }

    // ✅ Search restaurants by name/keyword
    @GetMapping("/search")
    public List<Restaurant> search(@RequestParam("q") String q) {
        return service.search(q);
    }
}
