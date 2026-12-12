package com.discuss.discuss.integration.controller.post;



import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.PostVote;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.support.AbstractApiIntegrationTest;
import com.discuss.discuss.enums.VoteType;
import com.discuss.discuss.repository.PostVoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PostFeedControllerIT extends AbstractApiIntegrationTest {
    @Autowired private PostVoteRepository votes;
    @Autowired private DataSource dataSource;

    @Test
    void trendingRanksRecentPublicPostsBeforePagination() throws Exception {
        User author = user(UserRole.USER);
        User viewer = user(UserRole.USER);
        Community publicCommunity = community(author, CommunityVisibility.PUBLIC);
        var recent = publishedPost(author, publicCommunity, "Trending fixture Recent");
        var older = publishedPost(author, publicCommunity, "Trending fixture Older");
        var unvoted = publishedPost(author, publicCommunity, "Trending fixture Unvoted");
        var expired = publishedPost(author, publicCommunity, "Trending fixture Expired");
        var privatePost = publishedPost(viewer, community(viewer, CommunityVisibility.PRIVATE), "Trending fixture Private");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("update posts set created_at = ? where id = ?", now.minusHours(2), recent.getId());
        jdbc.update("update posts set created_at = ? where id = ?", now.minusHours(24), older.getId());
        jdbc.update("update posts set created_at = ? where id = ?", now.minusDays(8), expired.getId());
        for (var post : List.of(recent, older, expired, privatePost)) {
            votes.save(PostVote.builder().post(post).user(viewer).voteType(VoteType.UP).build());
        }
        votes.save(PostVote.builder().post(older).user(author).voteType(VoteType.UP).build());

        mvc.perform(get("/posts").with(as(viewer)).param("tab", "trending").param("q", "Trending fixture").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].id").value(recent.getId().toString()));
        mvc.perform(get("/posts").with(as(viewer)).param("tab", "trending").param("q", "Trending fixture").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(older.getId().toString()));
        mvc.perform(get("/posts").with(as(viewer)).param("tab", "trending").param("q", "Trending fixture").param("page", "2").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(unvoted.getId().toString()));
    }

    @Test
    void limitsFeedsToRequestedAuthorOrCommunity() throws Exception {
        User author = user(UserRole.USER);
        User another = user(UserRole.USER);
        Community first = community(author, CommunityVisibility.PUBLIC);
        Community second = community(another, CommunityVisibility.PUBLIC);
        publishedPost(author, first, "First title");
        publishedPost(another, second, "Other title");

        mvc.perform(get("/communities/{name}/posts", first.getName()).with(as(author)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("First title"));
        mvc.perform(get("/users/{username}/posts", another.getUsername()).with(as(author)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Other title"));
    }
}
