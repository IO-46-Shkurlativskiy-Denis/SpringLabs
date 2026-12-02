package com.example.news_portal.controller;

import com.example.news_portal.model.News;
import com.example.news_portal.service.NewsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    //Перегляд усіх новин, фільтрація та пошук
    @GetMapping("/")
    public String viewNews(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<News> newsList;
        String activeFilter;

        if (category != null && !category.isBlank()) {
            newsList = newsService.getNewsByCategory(category);
            activeFilter = "Категорія: " + category;
        } else if (keyword != null && !keyword.isBlank()) {
            newsList = newsService.searchNews(keyword);
            activeFilter = "Пошук за словом: \"" + keyword + "\"";
        } else {
            newsList = newsService.getAllNews();
            activeFilter = "Усі новини";
        }

        model.addAttribute("newsList", newsList);
        model.addAttribute("categories", newsService.getCategories());
        model.addAttribute("activeFilter", activeFilter);
        model.addAttribute("newsService", newsService);
        model.addAttribute("beansInfo", newsService.getBeansDiagnosticInfo());

        return "index";
    }

    // Створення нової новини
    @PostMapping("/admin/news")
    public String addNews(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam String content) {

        newsService.createNews(title, content, category);
        return "redirect:/";
    }
}