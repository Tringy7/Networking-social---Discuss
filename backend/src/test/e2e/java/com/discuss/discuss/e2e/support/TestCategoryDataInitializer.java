package com.discuss.discuss.e2e.support;

import com.discuss.discuss.entity.Category;
import com.discuss.discuss.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Supplies workflow tests with the categories required to create communities. */
@Component
@Profile("test")
@RequiredArgsConstructor
@Order(1)
public class TestCategoryDataInitializer implements CommandLineRunner {
    private record Seed(String name, String slug) {}

    private static final List<Seed> CATEGORIES = List.of(
            new Seed("Art & Design", "art-design"),
            new Seed("Careers & Work", "careers-work"),
            new Seed("Education & Learning", "education-learning"),
            new Seed("Gaming", "gaming"),
            new Seed("Programming", "programming"),
            new Seed("Technology", "technology")
    );

    private final CategoryRepository categories;

    @Override
    @Transactional
    public void run(String... args) {
        Set<String> existing = categories.findAllSlugs();
        categories.saveAll(CATEGORIES.stream()
                .filter(seed -> !existing.contains(seed.slug()))
                .map(seed -> Category.builder().name(seed.name()).slug(seed.slug()).build())
                .toList());
    }
}
