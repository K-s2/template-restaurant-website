package com.example.restaraunt.template.restaraunt.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
public class RestaurantController {

    @Value("${restaurant.name:My Restaurant}")
    private String restaurantName;

    @Value("${restaurant.photoUrl:https://example.com/default.jpg}")
    private String photoUrl;

    @GetMapping("/api/config")
    public Map<String, String> getConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("name", restaurantName == null ? "" : restaurantName);
        config.put("photoUrl", photoUrl == null ? "" : photoUrl);
        return config;
    }
}
// Deprecated/placeholder file to avoid duplicate controller during refactor
// Actual controller is in package: com.example.restaraunt.template.restraunt_template.controller

// Placeholder: controller moved to
// package com.example.restaraunt.template.restraunt_template.controller

