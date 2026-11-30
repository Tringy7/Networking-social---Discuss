package com.discuss.discuss.service.admin;

import com.discuss.discuss.enums.*;
import com.discuss.discuss.service.admin.AdminService;
import com.discuss.discuss.service.user.UserService;
import com.discuss.discuss.service.community.CommunityService;
import com.discuss.discuss.service.post.PostQueryService;
import com.discuss.discuss.service.comment.CommentService;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {
    @Test
    void statsKeepsUserCommunityPostAndCommentCountsInTheirCorrectFields() {
        var users = mock(UserService.class);
        var communities = mock(CommunityService.class);
        var posts = mock(PostQueryService.class);
        var comments = mock(CommentService.class);
        when(users.countAll()).thenReturn(10L);
        when(users.countByStatus(UserStatus.ACTIVE)).thenReturn(7L);
        when(users.countByStatus(UserStatus.LOCKED)).thenReturn(3L);
        when(communities.countAll()).thenReturn(8L);
        when(communities.countByStatus(CommunityStatus.ACTIVE)).thenReturn(6L);
        when(communities.countByStatus(CommunityStatus.BANED)).thenReturn(2L);
        when(posts.countAll()).thenReturn(20L);
        when(comments.countAll()).thenReturn(30L);
        var result = new AdminService(users, communities, posts, comments).stats();
        assertThat(result.getUsers().total()).isEqualTo(10L);
        assertThat(result.getUsers().active()).isEqualTo(7L);
        assertThat(result.getUsers().suspended()).isEqualTo(3L);
        assertThat(result.getCommunities().total()).isEqualTo(8L);
        assertThat(result.getCommunities().active()).isEqualTo(6L);
        assertThat(result.getCommunities().suspended()).isEqualTo(2L);
        assertThat(result.getPosts().total()).isEqualTo(20L);
        assertThat(result.getComments().total()).isEqualTo(30L);
    }
}
