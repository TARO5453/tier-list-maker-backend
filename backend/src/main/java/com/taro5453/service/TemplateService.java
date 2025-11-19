package com.taro5453.service;

import com.taro5453.entity.Category;
import com.taro5453.entity.Item;
import com.taro5453.entity.Template;
import com.taro5453.entity.User;
import com.taro5453.repository.ItemRepository;
import com.taro5453.repository.TemplateRepository;
import com.taro5453.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    @Autowired
    public TemplateService(TemplateRepository templateRepository,  UserRepository userRepository, ItemRepository itemRepository) {
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
    }
    /*
        Create a template without items
     */
    public Optional<Template> createTemplate(String name, String description, Category category, boolean personal, int userId) {
        // Input validation
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty() || name == null || name.isBlank() ||
                category == null || templateRepository.existsByNameIgnoreCase(name)) return Optional.empty();
        // Handle the input
        if (description == null || description.isBlank()) description = "";

        // Create template
        Template template = new Template();
        template.setName(name);
        template.setDescription(description);
        template.setCategory(category);
        template.setPersonal(personal);
        template.setCreator(user.get());
        template.setItems(new ArrayList<>()); // Empty item list
        return Optional.of(templateRepository.save(template));
    }
    /*
        Create a template with items
     */
    public Optional<Template> createTemplate(String name, String description, Category category, boolean personal, int creatorId, List<String> imageUrls) {
        Optional<Template> template = createTemplate(name, description, category, personal, creatorId);
        if (template.isEmpty()) return template;
        List<Item> items = new ArrayList<>();
        // Creating items
        for (String imageUrl : imageUrls) {
            Item newItem = new Item();
            newItem.setImageUrl(imageUrl);
            newItem.setTemplate(template.get());
            items.add(newItem);
        }
        template.get().setItems(items);
        return Optional.of(templateRepository.save(template.get()));
    }
    public Optional<Template> getTemplateById(int id) {
        return templateRepository.findById(id);
    }
    public List<Template> getPublicTemplates() {
        return templateRepository.findAllByPersonal(false);
    }
    public List<Template> getTemplatesByUser(int userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) return templateRepository.findAllByCreator(user.get());
        return new ArrayList<>();
    }
    public boolean deleteTemplate(int templateId, int userId) {
        Optional<Template> template = templateRepository.findById(templateId);
        // TemplateID doesnt exist in the database
        if (template.isEmpty()) return false;
        // User can only delete their templates
        if (template.get().getCreator().getId() == userId) {
            // Items in the templates will also get deleted
            templateRepository.deleteById(templateId);
            return true;
        }
        return false;
    }
    public Optional<Template> updateTemplate(int templateId, String name, String description, Category category, boolean personal, int userId) {
        Optional<Template> template = templateRepository.findById(templateId);
        // If template doesn't exist
        if (template.isEmpty()) return Optional.empty();
        // Input validation
        if (name == null || name.isBlank() || category == null) return Optional.empty();
        // User can only modify their templates
        if (template.get().getCreator().getId() == userId) {
            if (description == null || description.isBlank()) description = "";
            // Get the template from database and modify the fields
            if(templateRepository.existsByNameIgnoreCase(name) &&
                    !template.get().getName().equalsIgnoreCase(name)) {
                // Template name cannot be repeated unless it's same as the current name
                return Optional.empty();
            }
            template.get().setName(name);
            template.get().setDescription(description);
            template.get().setCategory(category);
            template.get().setPersonal(personal);
            return Optional.of(templateRepository.save(template.get()));
        }
        return Optional.empty();
    }
    public Optional<Item> addItemToTemplate(int templateId, String imageUrl, int userId) {
        Optional<Template> template = templateRepository.findById(templateId);
        // If template or imageUrl doesn't exist
        if (template.isEmpty() || imageUrl == null) return Optional.empty();
        // User can only add item to their templates
        if (template.get().getCreator().getId() == userId) {
            // Get the template from database and modify the fields
            // Create new item
            Item item = new Item();
            item.setImageUrl(imageUrl);
            item.setTemplate(template.get());
            // Update template
            template.get().getItems().add(item);
            templateRepository.save(template.get()); // Item is also automatically saved because of cascade
            return Optional.of(item);
        }
        return Optional.empty();
    }
    public boolean removeItem(int itemId, int templateId ,int userId) {
        Optional<Template> template = templateRepository.findById(templateId);
        Optional<Item> item = itemRepository.findById(itemId);
        // Validation
        if (template.isEmpty() || item.isEmpty()) return false;
        // User can only remove item to their templates
        if (template.get().getCreator().getId() == userId) {
            // Delete item from template
            template.get().getItems().remove(item.get());
            templateRepository.save(template.get());
            return true;
        }
        else return false;
    }
    List<Template> searchTemplates(String keyword){
        if (keyword == null || keyword.isBlank()) return new ArrayList<>();
        keyword = keyword.toLowerCase();
        return templateRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }
    List<Template> getTemplatesByCategory(Category category) {
        if (category == null) return new ArrayList<>();
        return templateRepository.findAllByCategory(category);
    }

}
