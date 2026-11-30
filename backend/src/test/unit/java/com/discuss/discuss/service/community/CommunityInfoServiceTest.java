package com.discuss.discuss.service.community;

import com.discuss.discuss.dto.community.*;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.repository.CommunityInfoRepository;
import com.discuss.discuss.service.community.*;
import com.discuss.discuss.service.media.MinioService;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunityInfoServiceTest {
    private final CommunityInfoRepository repository = mock(CommunityInfoRepository.class);
    private final CategoryService categories = mock(CategoryService.class);
    private final MinioService minio = mock(MinioService.class);
    private final CommunityInfoService service = new CommunityInfoService(repository, categories, minio, new CommunityRulesService());
    private final Community community = Community.builder().id(1L).visibility(CommunityVisibility.PUBLIC).build();

    @Test
    void createCommunityInfoStoresCategoryTrimmedDescriptionAndDefaultRules() {
        var category = new Category();
        when(categories.getCategoryById(2L)).thenReturn(category);
        when(repository.save(any())).thenAnswer(c -> c.getArgument(0));
        var result = service.createCommunityInfo(community, CreateCommunityRequestDTO.builder()
                .categoryId(2L).description(" Description ").build());
        assertThat(result.getCommunity()).isSameAs(community);
        assertThat(result.getCategory()).isSameAs(category);
        assertThat(result.getDescription()).isEqualTo("Description");
        assertThat(result.getRules()).isNotBlank();
    }

    @Test
    void updateInfoChangesProvidedDescriptionRulesCategoryAndVisibility() {
        var info = CommunityInfo.builder().community(community).description("Old").build();
        var category = new Category();
        when(repository.findByCommunity(community)).thenReturn(Optional.of(info));
        when(categories.getCategoryById(2L)).thenReturn(category);
        service.updateInfo(community, UpdateCommunityRequestDTO.builder().description(" New ").categoryId(2L)
                .rules("# Rules\r\nBe kind").visibility(CommunityVisibility.PRIVATE).build());
        assertThat(info.getDescription()).isEqualTo("New");
        assertThat(info.getCategory()).isSameAs(category);
        assertThat(info.getRules()).isEqualTo("# Rules\nBe kind");
        assertThat(community.getVisibility()).isEqualTo(CommunityVisibility.PRIVATE);
        verify(repository).save(info);
    }

    @Test
    void updateInfoPreservesOmittedFields() {
        var info = CommunityInfo.builder().community(community).description("Keep").rules("Keep rules").build();
        when(repository.findByCommunity(community)).thenReturn(Optional.of(info));
        service.updateInfo(community, new UpdateCommunityRequestDTO());
        assertThat(info.getDescription()).isEqualTo("Keep");
        assertThat(info.getRules()).isEqualTo("Keep rules");
        assertThat(community.getVisibility()).isEqualTo(CommunityVisibility.PUBLIC);
        verifyNoInteractions(categories);
    }

    @Test
    void getCommunityInfoByCommunityRejectsMissingInformation() {
        assertThatExceptionOfType(CommunityException.class).isThrownBy(() -> service.getCommunityInfoByCommunity(community))
                .extracting(CommunityException::getError).isEqualTo(CommunityErrorCode.COMMUNITY_INFORMATION_NOT_FOUND);
    }

    @Test
    void buildImageUrlReturnsNullForMissingKeyWithoutCallingStorage() {
        assertThat(service.buildImageUrl(null)).isNull();
        verifyNoInteractions(minio);
    }

    @Test
    void buildImageUrlUsesPublicStorageUrlForExistingKey() {
        when(minio.buildFileUrl("communities/avatar.png")).thenReturn("https://media.example.test/avatar.png");
        assertThat(service.buildImageUrl("communities/avatar.png")).isEqualTo("https://media.example.test/avatar.png");
    }

    @Test
    void resolveRulesUsesDefaultForBlankInput() {
        assertThat(service.resolveRules(" ")).isEqualTo(new CommunityRulesService().getDefaultRules());
    }
}
