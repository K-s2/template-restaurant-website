package com.example.restaraunt.template.restaraunt.сontroller;

import com.example.restaraunt.template.restaraunt.model.MenuItem;
import com.example.restaraunt.template.restaraunt.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Для фронтенда
public class MenuController {

    @Autowired
    private MenuItemRepository menuItemRepository;

    // GET /api/menu - получить все блюда
    @GetMapping("/menu")
    public ResponseEntity<List<MenuItem>> getAllMenuItems() {
        List<MenuItem> menuItems = menuItemRepository.findByIsAvailableTrue();
        return ResponseEntity.ok(menuItems);
    }

    // GET /api/menu/{id} - получить блюдо по ID
    @GetMapping("/menu/{id}")
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable Long id) {
        Optional<MenuItem> menuItem = menuItemRepository.findById(id);
        return menuItem.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/menu/category/{category} - получить блюда по категории
    @GetMapping("/menu/category/{category}")
    public ResponseEntity<List<MenuItem>> getMenuItemsByCategory(@PathVariable String category) {
        List<MenuItem> menuItems = menuItemRepository.findByCategoryAndIsAvailableTrue(category);
        return ResponseEntity.ok(menuItems);
    }

    // GET /api/categories - получить все категории
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = menuItemRepository.findAllCategories();
        return ResponseEntity.ok(categories);
    }

    // GET /api/menu/search - поиск по названию
    @GetMapping("/menu/search")
    public ResponseEntity<List<MenuItem>> searchMenuItems(@RequestParam String name) {
        List<MenuItem> menuItems = menuItemRepository.findByNameContainingIgnoreCaseAndIsAvailableTrue(name);
        return ResponseEntity.ok(menuItems);
    }
}
