package com.example.restaraunt.template.restaraunt.сontroller;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.restaraunt.template.restaraunt.model.MenuItem;
import com.example.restaraunt.template.restaraunt.repository.MenuItemRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Для фронтенда
public class MenuController {

    @Autowired
    private MenuItemRepository menuItemRepository;
    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    private static final Logger log = LoggerFactory.getLogger(MenuController.class);

    // sensible defaults, can be configured in application.properties if you like
    private static final long MAX_UPLOAD_BYTES = 5 * 1024 * 1024; // 5MB

    // GET /api/menu - получить все блюда
    @GetMapping("/menu")
    public ResponseEntity<List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto>> getAllMenuItems() {
        // Use DTO projection to avoid fetching large LOB data (image_data)
        List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> menuItems = menuItemRepository.findAvailableMenuItemDtos();
        return ResponseEntity.ok(menuItems);
    }

    // GET /api/menu/{id} - получить блюдо по ID
    @GetMapping("/menu/{id}")
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable Long id) {
        Optional<MenuItem> menuItem = menuItemRepository.findById(id);
        return menuItem.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/menu/category/{category} - получить блюда по категории (без image_data)
    @GetMapping("/menu/category/{category}")
    public ResponseEntity<List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto>> getMenuItemsByCategory(@PathVariable String category) {
        List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> menuItems = menuItemRepository.findAvailableMenuItemDtosByCategory(category);
        return ResponseEntity.ok(menuItems);
    }

    // GET /api/categories - получить все категории
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = menuItemRepository.findAllCategories();
        return ResponseEntity.ok(categories);
    }

    // GET /api/menu/search - поиск по названию (без image_data)
    @GetMapping("/menu/search")
    public ResponseEntity<List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto>> searchMenuItems(@RequestParam String name) {
        List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> menuItems = menuItemRepository.findAvailableMenuItemDtosByNameContainingIgnoreCase(name);
        return ResponseEntity.ok(menuItems);
    }

    // GET /api/menu/{id}/image - вернуть бинарное изображение, если хранится в БД
    @GetMapping(value = "/menu/{id}/image")
    public ResponseEntity<byte[]> getMenuImage(@PathVariable Long id) {
        // Use repository projections to fetch only image bytes or imageUrl — avoid loading entity which may trigger LOB handling
        byte[] data = menuItemRepository.findImageDataById(id);
        if (data != null && data.length > 0) {
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(data);
        }

        // if no bytes, try to read imageUrl via projection and redirect
        String imageUrl = menuItemRepository.findImageUrlById(id);
        if (imageUrl != null && !imageUrl.isBlank()) {
            return ResponseEntity.status(302).location(URI.create(imageUrl)).build();
        }

        return ResponseEntity.notFound().build();
    }

    // POST /api/menu/{id}/image - загрузить/обновить изображение для пункта меню (multipart)
    @PostMapping(value = "/menu/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMenuImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        // Basic validation to avoid returning 500 on malformed or huge uploads
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("Missing file upload (multipart/form-data 'file' field)");
        }

        // Limit file size to sane value (also configure spring.servlet.multipart.* in properties)
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            return ResponseEntity.status(413).body("File too large (max 5MB)");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            // don't accept unknown content types — helps avoid accidental non-image uploads
            return ResponseEntity.status(415).body("Unsupported media type: please upload an image");
        }

        try {
            // Avoid loading the full entity (which triggers LOB read) — use existence check then update directly
            if (!menuItemRepository.existsById(id)) return ResponseEntity.notFound().build();

            // Use JdbcTemplate to write bytes directly to the bytea column — avoids any Blob/OID type handling
            int count = jdbcTemplate.update("UPDATE menu_items SET image_data = ? WHERE id = ?", new Object[]{file.getBytes(), id});
            if (count == 1) {
                return ResponseEntity.ok().build();
            } else {
                log.warn("Update of image_data for menu id {} affected {} rows", id, count);
                return ResponseEntity.status(500).body("Failed to update image (unexpected DB result)");
            }
        } catch (Exception ex) {
            // keep exception logged with a clear message — don't leak internals to the client
            log.error("Failed to save uploaded image for menu id {}: {}", id, ex.toString());
            return ResponseEntity.status(500).body("Unable to save image, check server logs");
        }
    }
}
