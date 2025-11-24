package com.example.restaraunt.template.restaraunt.repository;


import com.example.restaraunt.template.restaraunt.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // Найти все доступные блюда
    List<MenuItem> findByIsAvailableTrue();

    // Найти по категории
    List<MenuItem> findByCategoryAndIsAvailableTrue(String category);

    // Найти по названию (поиск)
    List<MenuItem> findByNameContainingIgnoreCaseAndIsAvailableTrue(String name);

    // Получить все категории
    @Query("SELECT DISTINCT m.category FROM MenuItem m WHERE m.isAvailable = true")
    List<String> findAllCategories();
}
