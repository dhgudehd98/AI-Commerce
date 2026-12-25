package com.sh.aicommerce.recommendation.controller;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RecommendationPreviewControllerTest {
    @Test
    void 추천_화면에_컨텍스트_경로를_포함한_API_URL을_렌더링한다() throws Exception {
        var templates = new ClassLoaderTemplateResolver();
        templates.setPrefix("templates/");
        templates.setSuffix(".html");
        templates.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templates);
        var views = new ThymeleafViewResolver();
        views.setTemplateEngine(engine);
        views.setCharacterEncoding("UTF-8");

        MockMvcBuilders.standaloneSetup(new RecommendationPreviewController())
                .setViewResolvers(views).build()
                .perform(get("/shop/api/recommend/preview").contextPath("/shop"))
                .andExpect(status().isOk())
                .andExpect(view().name("recommendation/preview"))
                .andExpect(content().string(containsString("href=\"/shop/api/recommend\"")));
    }
}
