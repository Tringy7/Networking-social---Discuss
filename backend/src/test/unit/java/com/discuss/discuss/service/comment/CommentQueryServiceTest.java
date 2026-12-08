package com.discuss.discuss.service.comment;

import com.discuss.discuss.dto.comment.CommentResponseDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.exception.post.*;
import com.discuss.discuss.repository.CommentRepository;
import com.discuss.discuss.service.comment.*;
import com.discuss.discuss.service.post.PostSupport;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentQueryServiceTest {
    private final CommentRepository repository = mock(CommentRepository.class);
    private final UserService users = mock(UserService.class);
    private final PostSupport posts = mock(PostSupport.class);
    private final CommentSupport support = mock(CommentSupport.class);
    private final CommentQueryService service = new CommentQueryService(repository, users, posts, support);
    private final User user = User.builder().id(1L).build();
    private final Post post = new Post();

    @Test
    void listReturnsCommentsInRepositoryOrderAfterReadCheck() {
        when(users.getCurrentUserOrNull()).thenReturn(user);
        when(posts.findPublished(3L)).thenReturn(post);
        var comment = new Comment();
        var response = new CommentResponseDTO();
        when(repository.findByPostIdOrderByCreatedAtAscIdAsc(3L)).thenReturn(List.of(comment));
        when(support.toResponse(comment, user)).thenReturn(response);
        assertThat(service.listPostComments(3L)).containsExactly(response);
        verify(posts).requireRead(post, user);
    }

    @Test
    void listDoesNotLoadCommentsWhenPostReadIsDenied() {
        when(users.getCurrentUserOrNull()).thenReturn(user);
        when(posts.findPublished(3L)).thenReturn(post);
        doThrow(new PostException(PostErrorCode.POST_NOT_FOUND)).when(posts).requireRead(post, user);
        assertThatExceptionOfType(PostException.class).isThrownBy(() -> service.listPostComments(3L));
        verifyNoInteractions(repository, support);
    }
}
