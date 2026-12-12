package com.discuss.discuss.service.admin;
import com.discuss.discuss.dto.community.CategoryRequestDTO;
import com.discuss.discuss.dto.community.CategoryResponseDTO;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.service.community.CategoryService;
import com.discuss.discuss.utils.annotation.auth.HasRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@RequiredArgsConstructor
@HasRole("ADMIN")
public class AdminCategoryService {
    private final CategoryService categoryService;
    private final ActivityLogService activityLogService;
    public List<CategoryResponseDTO> listCategories() {
        return categoryService.findAll();
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {
        CategoryResponseDTO result = categoryService.createCategory(request);
        activityLogService.record("CREATE_CATEGORY", "CATEGORY", result.id(), null);
        return result;
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO request) {
        CategoryResponseDTO result = categoryService.updateCategory(id, request);
        activityLogService.record("UPDATE_CATEGORY", "CATEGORY", id, null);
        return result;
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryService.deleteCategory(id);
        activityLogService.record("DELETE_CATEGORY", "CATEGORY", id, null);
    }
}
