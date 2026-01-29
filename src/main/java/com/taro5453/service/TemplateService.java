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
import java.util.stream.Collectors;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final FileStorageService fileStorageService;

    @Autowired
    public TemplateService(TemplateRepository templateRepository, UserRepository userRepository, ItemRepository itemRepository, FileStorageService fileStorageService) {
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.fileStorageService = fileStorageService;
    }
    /*
        Create a template with items
     */
    public Optional<Template> createTemplate(String name, String description, Category category, boolean personal, int userId, List<String> imageUrls) {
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

        // Create items if imageFileName is provided
        if (imageUrls != null && !imageUrls.isEmpty()) {
            List<Item> items = new ArrayList<>();
            // Creating items
            for (String imageFileName : imageUrls) {
                Item newItem = new Item();
                newItem.setImageFileName(imageFileName);
                newItem.setTemplate(template);
                items.add(newItem);
            }
            template.setItems(items);
        } else {
            // If items are not provided, set an empty list
            template.setItems(new ArrayList<>());
        }
        return Optional.of(templateRepository.save(template));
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
            // Get all filenames
            List<String> fileNames = template.get().getItems().stream()
                    .map(Item::getImageFileName)
                    .toList();
            // Items in the templates will also get deleted
            templateRepository.deleteById(templateId);
            // Delete the files
            for (String fileName : fileNames) {
                try {
                    fileStorageService.delete(fileName);
                }
                catch (Exception e) {
                    System.err.println("Failed to delete file: " + fileName + "\nError: " + e.getMessage());
                }
            }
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
    public Optional<Item> addItemToTemplate(int templateId, String imageFileName, int userId) {
        Optional<Template> template = templateRepository.findById(templateId);
        // If template or imageFileName doesn't exist
        if (template.isEmpty() || imageFileName == null) return Optional.empty();
        // User can only add item to their templates
        if (template.get().getCreator().getId() == userId) {
            // Get the template from database and modify the fields
            // Create new item
            Item item = new Item();
            item.setImageFileName(imageFileName);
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
            // Store fileName
            String fileName = item.get().getImageFileName();
            // Delete item from template
            template.get().getItems().remove(item.get());
            templateRepository.save(template.get());
            try {
                fileStorageService.delete(fileName);
            }
            catch (Exception e) {
                System.err.println("Failed to delete file: " + fileName + "\nError: " + e.getMessage());
            }
            return true;
        }
        else return false;
    }
    public List<Template> searchTemplates(String keyword){
        if (keyword == null || keyword.isBlank()) return new ArrayList<>();
        keyword = keyword.toLowerCase();
        return templateRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndPersonalFalse(keyword, keyword);
    }
    public List<Template> getTemplates(Category category) {
        if (category == null) return new ArrayList<>();
        return templateRepository.findAllByCategoryAndPersonalFalse(category);
    }
    public List<Template> getTemplates(User user, boolean personal, Category category) {
        if (category == null) return new ArrayList<>();
        return templateRepository.findAllByCreatorAndPersonalAndCategory(user, personal, category);
    }

}
