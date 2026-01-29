package com.taro5453.controller;

import com.taro5453.entity.Category;
import com.taro5453.entity.Item;
import com.taro5453.entity.Template;
import com.taro5453.entity.User;
import com.taro5453.service.FileStorageService;
import com.taro5453.service.TemplateService;
import com.taro5453.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final TemplateService templateService;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    @Autowired
    public TemplateController(TemplateService templateService,  UserService userService, FileStorageService fileStorageService) {
        this.templateService = templateService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }
    @PostMapping
    public Map<String, Object> createTemplate(@RequestParam String name,
                                              @RequestParam String description,
                                              @RequestParam String category,
                                              @RequestParam boolean personal,
                                              @RequestParam List<MultipartFile> imageFiles
                                              ,Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        // User is already authenticated no need to check
        Optional<User> user = userService.getUser(auth.getName());
        // Make sure that category is one of the category enums
        Category categoryEnum;
        try {
            categoryEnum = Category.valueOf(category.toUpperCase());
            if  (user.isPresent()) {
                // Upload files and store the filenames
                List<String> fileNames = new ArrayList<>();
                for (MultipartFile file : imageFiles) {
                    if (!file.isEmpty()) {
                        String fileName = fileStorageService.upload(file);
                        fileNames.add(fileName);
                    }
                }
                Optional<Template> template = templateService.createTemplate(name, description, categoryEnum, personal, user.get().getId(), fileNames);
                if (template.isPresent()) {
                    json.put("template", template.get());
                    json.put("message", "Template created successfully");
                    json.put("success", true);
                    return json;
                }
                else json.put("message", "Template creation failed. Please try again");
            }
            else json.put("message", "Username not found");
        }
        catch (IllegalArgumentException e) {
            json.put("message", "Invalid category");
        }
        json.put("success", false);
        return json;
    }
    @GetMapping("/all")
    public Map<String, Object> getAllTemplates(@RequestParam String category,
                                               @RequestParam boolean personal,
                                               Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<User> user = userService.getUser(auth.getName());
        Category categoryEnum;
        try {
            categoryEnum = Category.valueOf(category.toUpperCase());
            if  (user.isPresent()) {
                List<Template> templates;
                if (categoryEnum == Category.NONE && !personal) templates = templateService.getPublicTemplates();
                else templates = templateService.getTemplates(user.get(), personal, categoryEnum);
                json.put("templates", templates);
                json.put("message", "Template searched successfully");
                json.put("success", true);
                return json;
            }
            else json.put("message", "Username not found");
        }
        catch (IllegalArgumentException e) {
            json.put("message", "Invalid category");
        }
        json.put("success", false);
        return json;
    }
    @GetMapping("/{templateId}")
    public Map<String, Object> getTemplateById(@PathVariable int templateId,
                                               Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<Template> template = templateService.getTemplateById(templateId);
        if (template.isPresent()) {
            // If template is personal and is not own by user
            if ((template.get().isPersonal() && !template.get().getCreator().getUsername().equalsIgnoreCase(auth.getName()))) {
                json.put("message", "You do not have permission to access this template");
            }
            else {
                json.put("template", template.get());
                json.put("message", "Template found successfully");
                json.put("success", true);
                return json;
            }
        }
        else json.put("message", "Template not found");
        json.put("success", false);
        return json;
    }
    @GetMapping("/my")
    public Map<String, Object> getMyTemplate(Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<User> user = userService.getUser(auth.getName());
        if (user.isPresent()) {
            List<Template> templates = templateService.getTemplatesByUser(user.get().getId());
            json.put("templates", templates);
            json.put("message", "Template found successfully");
            json.put("success", true);
        }
        else {
            json.put("message", "Username not found");
            json.put("success", false);
        }
        return json;
    }
    @GetMapping("/search")
    public Map<String, Object> searchTemplates(@RequestParam String keyword) {
        Map<String, Object> json = new HashMap<>();
        List<Template> templates = templateService.searchTemplates(keyword);
        json.put("templates", templates);
        json.put("message", "Template searched successfully");
        json.put("success", true);
        return json;
    }
    @GetMapping("/category/{category}")
    public Map<String, Object> getTemplatesByCategory(@PathVariable String category) {
        Map<String, Object> json = new HashMap<>();
        Category categoryEnum;
        try {
            categoryEnum = Category.valueOf(category.toUpperCase());
            List<Template> templates = templateService.getTemplates(categoryEnum);
            json.put("templates", templates);
            json.put("message", "Template found successfully");
            json.put("success", true);
            return json;
        }
        catch (IllegalArgumentException e) {
            json.put("message", "Invalid category");
        }
        json.put("success", false);
        return json;
    }
    @PutMapping("/{templateId}")
    public Map<String, Object> updateTemplateById(@PathVariable int templateId,
                                                  @RequestParam String name,
                                                  @RequestParam String description,
                                                  @RequestParam String category,
                                                  @RequestParam boolean personal,
                                                  Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        // User is already authenticated no need to check
        Optional<User> user = userService.getUser(auth.getName());
        // Make sure that category is one of the category enums
        Category categoryEnum;
        try {
            categoryEnum = Category.valueOf(category.toUpperCase());
            if  (user.isPresent()) {
                Optional<Template> template = templateService.updateTemplate(templateId, name, description, categoryEnum, personal, user.get().getId());
                if (template.isPresent()) {
                    json.put("template", template.get());
                    json.put("message", "Template updated successfully");
                    json.put("success", true);
                    return json;
                }
                else json.put("message", "Template creation failed. Please try again");
            }
            else json.put("message", "Username not found");
        }
        catch (IllegalArgumentException e) {
            json.put("message", "Invalid category");
        }
        json.put("success", false);
        return json;
    }
    @PostMapping("/{templateId}/items")
    public Map<String, Object> addItemToTemplate(@PathVariable int templateId,
                                                 @RequestParam("imageFile") MultipartFile imageFile,
                                                 Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<User> user = userService.getUser(auth.getName());
        if (user.isPresent() && !imageFile.isEmpty()) {
            String fileName = fileStorageService.upload(imageFile);
            Optional<Item> item = templateService.addItemToTemplate(templateId, fileName, user.get().getId());
            if (item.isPresent()) {
                json.put("item", item.get());
                json.put("message", "Item added successfully");
                json.put("success", true);
                return json;
            }
            else json.put("message", "Item not found");
        }
        else json.put("message", "Username not found");
        json.put("success", false);
        return json;
    }
    @DeleteMapping("/{templateId}")
    public Map<String, Object> deleteTemplateById(@PathVariable int templateId,
                                                  Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<User> user = userService.getUser(auth.getName());
        if (user.isPresent()) {
            if (templateService.deleteTemplate(templateId, user.get().getId())) {
                json.put("message", "Template removed successfully");
                json.put("success", true);
                return json;
            }
            else json.put("message", "Template removal failed");
        }
        else json.put("message", "Username not found");
        json.put("success", false);
        return json;
    }
    @DeleteMapping("/{templateId}/items/{itemId}")
    public Map<String, Object> removeItem(@PathVariable int templateId,@PathVariable int itemId,  Authentication auth) {
        Map<String, Object> json = new HashMap<>();
        Optional<User> user = userService.getUser(auth.getName());
        if (user.isPresent()) {
            if (templateService.removeItem(itemId, templateId, user.get().getId())) {
                json.put("message", "Item removed successfully");
                json.put("success", true);
                return json;
            }
            else {
                json.put("message", "Item removal failed");
            }
        }
        else json.put("message", "Username not found");
        json.put("success", false);
        return json;
    }
}
