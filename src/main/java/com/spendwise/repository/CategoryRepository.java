package com.spendwise.repository;

import com.spendwise.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Returns system categories + user's custom categories.
     */
    @Query("SELECT c FROM Category c WHERE c.isSystem = true OR c.user.id = :userId ORDER BY c.isSystem DESC, c.name ASC")
    List<Category> findAllForUser(UUID userId);

    List<Category> findByUserIdAndIsSystemFalse(UUID userId);

    List<Category> findByIsSystemTrue();
}
