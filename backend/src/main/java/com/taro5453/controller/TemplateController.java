package com.taro5453.controller;

import com.taro5453.entity.Template;
import com.taro5453.service.TemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final TemplateService templateService;
    @Autowired
    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }
    @PostMapping
    public Map<String, Object> createTemplate(@RequestParam String name,
                                              @RequestParam String description,
                                              @RequestParam String category,
                                              @RequestParam boolean personal) {
return null;
    }
}
