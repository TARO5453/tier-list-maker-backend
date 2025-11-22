package com.taro5453.repository;

import com.taro5453.entity.Category;
import com.taro5453.entity.Template;
import com.taro5453.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TemplateRepository extends JpaRepository<Template,Integer> {
    boolean existsByName(String name);
    List<Template> findAllByCategoryAndPersonalFalse(Category category);
    List<Template> findAllByPersonal(boolean personal);
    List<Template> findAllByCreator(User user);
    List<Template> findAllByCreatorAndPersonalAndCategory(User user,  boolean personal, Category category);
    List<Template> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndPersonalFalse(String name, String description);

    boolean existsByNameIgnoreCase(String name);
}
