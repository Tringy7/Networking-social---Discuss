package com.discuss.discuss.service.admin;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.post.PostResponseDTO;
import com.discuss.discuss.enums.PostStatus;
import com.discuss.discuss.service.admin.AdminPostService;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.service.post.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminPostServiceTest {
    private final PostQueryService queries = mock(PostQueryService.class);
    private final PostService posts = mock(PostService.class);
    private final ActivityLogService audit = mock(ActivityLogService.class);
    private final AdminPostService service = new AdminPostService(queries, posts, audit);

    @Test
    void getPostsPassesStatusCommunityAndSearchToManagementQuery() {
        var page = PageRequest.of(0, 10);
        var response = new PageResponseDTO<PostResponseDTO>();
        when(queries.listForAdmin(page, PostStatus.DELETED, "java", "title")).thenReturn(response);
        assertThat(service.getPosts(page, PostStatus.DELETED, "java", "title")).isSameAs(response);
    }

    @Test
    void getDetailUsesManagementLookup() {
        var response = mock(PostResponseDTO.class);
        when(queries.getForAdmin(3L)).thenReturn(response);
        assertThat(service.getDetail(3L)).isSameAs(response);
    }

    @Test
    void deleteAuditsAfterSuccessfulDeletion() {
        service.deletePost(3L);
        var order = inOrder(posts, audit);
        order.verify(posts).deleteForAdmin(3L);
        order.verify(audit).record("DELETE_POST", "POST", 3L, null);
    }

    @Test
    void deleteDoesNotAuditWhenDeletionFails() {
        doThrow(new IllegalStateException("rejected")).when(posts).deleteForAdmin(3L);
        assertThatThrownBy(() -> service.deletePost(3L)).hasMessage("rejected");
        verifyNoInteractions(audit);
    }

    @Test
    void restoreReturnsRestoredResponseAndAuditsItsStatus() {
        var response = mock(PostResponseDTO.class);
        when(response.status()).thenReturn(PostStatus.PUBLISHED);
        when(posts.restoreForAdmin(3L)).thenReturn(response);
        assertThat(service.restorePost(3L)).isSameAs(response);
        verify(audit).record("RESTORE_POST", "POST", 3L, "PUBLISHED");
    }
}
