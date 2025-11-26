package com.example.restaraunt.template.restaraunt.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.restaraunt.template.restaraunt.model.MenuItem;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // Найти все доступные блюда
    List<MenuItem> findByIsAvailableTrue();

    @Query("SELECT new com.example.restaraunt.template.restaraunt.dto.MenuItemDto(m.id, m.name, m.description, m.price, m.category, m.imageUrl, m.isAvailable, m.cookingTimeMinutes, m.createdAt) FROM MenuItem m WHERE m.isAvailable = true")
    List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> findAvailableMenuItemDtos();

    @Query("SELECT new com.example.restaraunt.template.restaraunt.dto.MenuItemDto(m.id, m.name, m.description, m.price, m.category, m.imageUrl, m.isAvailable, m.cookingTimeMinutes, m.createdAt) FROM MenuItem m WHERE m.isAvailable = true AND m.category = :category")
    List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> findAvailableMenuItemDtosByCategory(String category);

    @Query("SELECT new com.example.restaraunt.template.restaraunt.dto.MenuItemDto(m.id, m.name, m.description, m.price, m.category, m.imageUrl, m.isAvailable, m.cookingTimeMinutes, m.createdAt) FROM MenuItem m WHERE m.isAvailable = true AND LOWER(m.name) LIKE CONCAT('%', LOWER(:name), '%')")
    List<com.example.restaraunt.template.restaraunt.dto.MenuItemDto> findAvailableMenuItemDtosByNameContainingIgnoreCase(String name);

    // Найти по категории
    List<MenuItem> findByCategoryAndIsAvailableTrue(String category);

    // Найти по названию (поиск)
    List<MenuItem> findByNameContainingIgnoreCaseAndIsAvailableTrue(String name);

    // Получить все категории
    @Query("SELECT DISTINCT m.category FROM MenuItem m WHERE m.isAvailable = true")
    List<String> findAllCategories();

    // Return raw image bytes for a single id (projection) — avoids loading full entity with LOB
    // Use native query to select the bytea column directly - avoids JDBC getBlob/getLong path
    // which would treat the LOB as a Postgres Large Object (OID). Returning byte[] here
    // ensures the driver returns the raw bytea bytes.
    @Query(value = "SELECT image_data FROM menu_items WHERE id = :id", nativeQuery = true)
    byte[] findImageDataById(Long id);

    // Update image bytes directly with a native update — avoids loading entity (and its LOB)
    @Modifying
    @Transactional
    @Query(value = "UPDATE menu_items SET image_data = :data WHERE id = :id", nativeQuery = true)
    int updateImageDataById(@Param("id") Long id, @Param("data") byte[] data);

    // Return imageUrl only (projection) so controller can fallback to redirect without loading the entity
    @Query("SELECT m.imageUrl FROM MenuItem m WHERE m.id = :id")
    String findImageUrlById(Long id);
}
