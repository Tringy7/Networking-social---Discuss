package com.discuss.discuss.service.community;

import com.discuss.discuss.dto.community.CategoryRequestDTO;
import com.discuss.discuss.entity.Category;
import com.discuss.discuss.exception.community.CommunityErrorCode;
import com.discuss.discuss.exception.community.CommunityException;
import com.discuss.discuss.repository.CategoryRepository;
import com.discuss.discuss.repository.CommunityInfoRepository;
import com.discuss.discuss.service.community.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final CommunityInfoRepository info = mock(CommunityInfoRepository.class);
    private final CategoryService service = new CategoryService(categories, info);

    @Test
    void findAllReturnsCategoryResponsesInRepositoryNameOrder() {
        when(categories.findAll(Sort.by("name"))).thenReturn(List.of(category()));
        assertThat(service.findAll()).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(4L);
            assertThat(dto.name()).isEqualTo("Java");
            assertThat(dto.slug()).isEqualTo("java");
        });
    }

    @Test
    void getCategoryByIdReturnsExistingCategory() {
        var category = existing();
        assertThat(service.getCategoryById(4L)).isSameAs(category);
    }

    @Test
    void getCategoryByIdRejectsMissingCategory() {
        assertError(() -> service.getCategoryById(4L), CommunityErrorCode.CATEGORY_NOT_FOUND);
    }

    @Test
    void createTrimsInputsAndReturnsThePersistedIdentity() {
        when(categories.saveAndFlush(any(Category.class))).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setId(9L);
            return saved;
        });
        var result = service.createCategory(new CategoryRequestDTO("  Java  ", " java "));
        assertThat(result.id()).isEqualTo(9L);
        assertThat(result.name()).isEqualTo("Java");
        assertThat(result.slug()).isEqualTo("java");
        verify(categories).existsByNameIgnoreCaseAndIdNot("Java", -1L);
        verify(categories).existsBySlugIgnoreCaseAndIdNot("java", -1L);
    }

    @Test
    void createRejectsDuplicateNameWithoutSaving() {
        when(categories.existsByNameIgnoreCaseAndIdNot("Java", -1L)).thenReturn(true);
        assertError(() -> service.createCategory(new CategoryRequestDTO("Java", "java")),
                CommunityErrorCode.CATEGORY_ALREADY_EXISTS);
        verify(categories, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsDuplicateSlugWithoutSaving() {
        when(categories.existsBySlugIgnoreCaseAndIdNot("java", -1L)).thenReturn(true);
        assertError(() -> service.createCategory(new CategoryRequestDTO("Java", "java")),
                CommunityErrorCode.CATEGORY_ALREADY_EXISTS);
        verify(categories, never()).saveAndFlush(any());
    }

    @Test
    void createTranslatesDatabaseConflictAfterTheUniquenessPrecheck() {
        when(categories.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("concurrent insert"));
        assertError(() -> service.createCategory(new CategoryRequestDTO("Java", "java")),
                CommunityErrorCode.CATEGORY_ALREADY_EXISTS);
    }

    @Test
    void updateExcludesItsOwnIdentityFromDuplicateChecks() {
        var category = existing();
        var result = service.updateCategory(4L, new CategoryRequestDTO(" Java ", " java "));
        assertThat(result.id()).isEqualTo(4L);
        verify(categories).existsByNameIgnoreCaseAndIdNot("Java", 4L);
        verify(categories).existsBySlugIgnoreCaseAndIdNot("java", 4L);
        verify(categories).saveAndFlush(category);
    }

    @Test
    void updateRejectsMissingCategoryWithoutSaving() {
        assertError(() -> service.updateCategory(4L, new CategoryRequestDTO("Java", "java")),
                CommunityErrorCode.CATEGORY_NOT_FOUND);
        verify(categories, never()).saveAndFlush(any());
    }

    @Test
    void deleteRemovesAnUnusedCategoryAndFlushesConstraints() {
        var category = existing();
        service.deleteCategory(4L);
        verify(categories).delete(category);
        verify(categories).flush();
    }

    @Test
    void deleteRejectsCategoryReferencedByCommunity() {
        existing();
        when(info.existsByCategoryId(4L)).thenReturn(true);
        assertError(() -> service.deleteCategory(4L), CommunityErrorCode.CATEGORY_IN_USE);
        verify(categories, never()).delete(any());
    }

    @Test
    void deleteTranslatesConstraintFailureWhenReferenceAppearsAfterPrecheck() {
        existing();
        doThrow(new DataIntegrityViolationException("concurrent reference")).when(categories).flush();
        assertError(() -> service.deleteCategory(4L), CommunityErrorCode.CATEGORY_IN_USE);
    }

    private Category category() {
        return Category.builder().id(4L).name("Java").slug("java").build();
    }

    private Category existing() {
        var category = category();
        when(categories.findById(4L)).thenReturn(Optional.of(category));
        return category;
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, CommunityErrorCode error) {
        assertThatExceptionOfType(CommunityException.class).isThrownBy(action)
                .extracting(CommunityException::getError).isEqualTo(error);
    }
}
