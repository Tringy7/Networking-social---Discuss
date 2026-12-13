package com.discuss.discuss.service.post;

import com.discuss.discuss.entity.Comment;
import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.CommunityMember;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.entity.PostContent;
import com.discuss.discuss.entity.PostSave;
import com.discuss.discuss.entity.PostVote;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.CommentStatus;
import com.discuss.discuss.enums.CommunityStatus;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.MembershipStatus;
import com.discuss.discuss.enums.PostStatus;
import com.discuss.discuss.enums.VoteType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Collection;

@Component
public class PostSpecifications {
    private static final int TRENDING_WINDOW_DAYS = 7;

    public Specification<Post> buildFeedSpecification(
            User currentUser, Community community, String username, String tab, String search) {
        LocalDateTime rankedAt = "trending".equals(tab) ? LocalDateTime.now() : null;
        Specification<Post> scope = visibleTo(currentUser)
                .and(inCommunity(community))
                .and(writtenBy(username))
                .and(matchesText(search));
        if (rankedAt != null) {
            scope = scope.and((root, query, cb) -> cb.and(
                    cb.equal(root.get("community").get("visibility"), CommunityVisibility.PUBLIC),
                    cb.greaterThanOrEqualTo(root.get("createdAt"), rankedAt.minusDays(TRENDING_WINDOW_DAYS))));
        }
        return scope.and(ordered(community != null, "popular".equals(tab), rankedAt));
    }

    public Specification<Post> buildSavedSpecification(User user, String search) {
        return visibleTo(user).and(savedBy(user)).and(matchesText(search));
    }

    public Specification<Post> buildJoinedRandomFeed(User user, long seed, Collection<Long> excluded) {
        return visibleTo(user).and(memberOf(user)).and(notInIds(excluded)).and(randomOrder(seed));
    }

    public Specification<Post> buildJoinedRandomFeed(User user, long seed, LocalDateTime before) {
        return visibleTo(user).and(memberOf(user)).and(createdBefore(before)).and(randomOrder(seed));
    }

    public Specification<Post> buildJoinedRecentFeed(User user, LocalDateTime since, Collection<Long> excluded) {
        return visibleTo(user).and(memberOf(user)).and(createdSince(since)).and(notInIds(excluded)).and(recentOrder());
    }

    public Specification<Post> buildJoinedRecentFeed(User user, LocalDateTime since, LocalDateTime until) {
        return visibleTo(user).and(memberOf(user)).and(createdSince(since)).and(createdBefore(until)).and(recentOrder());
    }

    public Specification<Post> buildPublicOutsideJoinedRecentFeed(User user, LocalDateTime since, Collection<Long> excluded) {
        return visibleTo(user).and(outsideMemberOf(user)).and(createdSince(since)).and(notInIds(excluded)).and(recentOrder());
    }

    public Specification<Post> buildPublicOutsideJoinedRecentFeed(User user, LocalDateTime since, LocalDateTime until) {
        return visibleTo(user).and(outsideMemberOf(user)).and(createdSince(since)).and(createdBefore(until)).and(recentOrder());
    }

    public Specification<Post> buildVisibleFillFeed(User user, Collection<Long> excluded) {
        return visibleTo(user).and(notInIds(excluded)).and(recentOrder());
    }

    private Specification<Post> memberOf(User user) {
        return (post, query, cb) -> {
            Subquery<Long> membership = query.subquery(Long.class);
            Root<CommunityMember> member = membership.from(CommunityMember.class);
            membership.select(member.get("id")).where(cb.equal(member.get("community"), post.get("community")),
                    cb.equal(member.get("user").get("id"), user.getId()),
                    cb.equal(member.get("status"), MembershipStatus.ACTIVE));
            return cb.or(cb.exists(membership), cb.equal(post.get("community").get("owner").get("id"), user.getId()));
        };
    }

    private Specification<Post> outsideMemberOf(User user) {
        return (post, query, cb) -> {
            Subquery<Long> membership = query.subquery(Long.class);
            Root<CommunityMember> member = membership.from(CommunityMember.class);
            membership.select(member.get("id")).where(cb.equal(member.get("community"), post.get("community")),
                    cb.equal(member.get("user").get("id"), user.getId()),
                    cb.equal(member.get("status"), MembershipStatus.ACTIVE));
            return cb.and(cb.equal(post.get("community").get("visibility"), CommunityVisibility.PUBLIC),
                    cb.not(cb.exists(membership)),
                    cb.or(cb.isNull(post.get("community").get("owner")),
                            cb.notEqual(post.get("community").get("owner").get("id"), user.getId())));
        };
    }

    private Specification<Post> createdSince(LocalDateTime since) {
        return (post, query, cb) -> cb.greaterThanOrEqualTo(post.get("createdAt"), since);
    }

    private Specification<Post> createdBefore(LocalDateTime until) {
        return (post, query, cb) -> cb.lessThan(post.get("createdAt"), until);
    }

    private Specification<Post> notInIds(Collection<Long> excluded) {
        return (post, query, cb) -> excluded.isEmpty() ? cb.conjunction() : cb.not(post.get("id").in(excluded));
    }

    private Specification<Post> randomOrder(long seed) {
        return (post, query, cb) -> {
            if (query.getResultType() != Long.class) query.orderBy(cb.asc(cb.function("rand", Double.class, cb.literal(seed))));
            return null;
        };
    }

    private Specification<Post> recentOrder() {
        return (post, query, cb) -> {
            if (query.getResultType() != Long.class) query.orderBy(cb.desc(post.get("createdAt")), cb.desc(post.get("id")));
            return null;
        };
    }

    public Specification<Post> buildTrashSpecification(User user) {
        return writtenByUserId(user.getId()).and(hasStatus(PostStatus.DELETED));
    }

    public Specification<Post> buildManagementSpecification(
            PostStatus status, String communityName, String search) {
        return hasStatus(status)
                .and(hasCommunityName(communityName))
                .and(matchesText(search == null ? null : search.trim()));
    }

    private Specification<Post> hasStatus(PostStatus status) {
        return (root, query, cb) -> status == null
                ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    private Specification<Post> hasCommunityName(String communityName) {
        return (root, query, cb) -> communityName == null || communityName.isBlank()
                ? cb.conjunction() : cb.equal(root.get("community").get("name"), communityName);
    }

    private Specification<Post> writtenByUserId(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    /** Post đã đăng, community còn hoạt động, và (community public hoặc currentUser là memberRoot active). */
    private Specification<Post> visibleTo(User currentUser) {
        if (currentUser == null) {
            return (postRoot, criteriaQuery, criteriaBuilder) -> criteriaBuilder.and(
                    criteriaBuilder.equal(postRoot.get("status"), PostStatus.PUBLISHED),
                    criteriaBuilder.equal(postRoot.get("community").get("status"), CommunityStatus.ACTIVE),
                    criteriaBuilder.equal(postRoot.get("community").get("visibility"), CommunityVisibility.PUBLIC));
        }
        return (postRoot, criteriaQuery, criteriaBuilder) -> {
            Subquery<Long> membershipQuery = criteriaQuery.subquery(Long.class);
            Root<CommunityMember> memberRoot = membershipQuery.from(CommunityMember.class);
            membershipQuery.select(memberRoot.get("id")).where(
                    criteriaBuilder.equal(memberRoot.get("community"), postRoot.get("community")),
                    criteriaBuilder.equal(memberRoot.get("user").get("id"), currentUser.getId()),
                    criteriaBuilder.equal(memberRoot.get("status"), MembershipStatus.ACTIVE));

            return criteriaBuilder.and(
                    criteriaBuilder.equal(postRoot.get("status"), PostStatus.PUBLISHED),
                    criteriaBuilder.equal(postRoot.get("community").get("status"), CommunityStatus.ACTIVE),
                    criteriaBuilder.or(criteriaBuilder.equal(postRoot.get("community").get("visibility"), CommunityVisibility.PUBLIC),
                            criteriaBuilder.exists(membershipQuery)));
        };
    }

    private Specification<Post> inCommunity(Community community) {
        return (postRoot, criteriaQuery, criteriaBuilder) -> community == null
                ? criteriaBuilder.conjunction() : criteriaBuilder.equal(postRoot.get("community"), community);
    }

    private Specification<Post> writtenBy(String username) {
        return (postRoot, criteriaQuery, criteriaBuilder) -> username == null
                ? criteriaBuilder.conjunction() : criteriaBuilder.equal(postRoot.get("user").get("username"), username);
    }

    /** Tìm trong title và nội dung Markdown. */
    private Specification<Post> matchesText(String searchKeyword) {
        if (searchKeyword == null || searchKeyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String searchPattern = likePattern(searchKeyword);
        return (postRoot, criteriaQuery, criteriaBuilder) -> {
            Subquery<Long> contentQuery = criteriaQuery.subquery(Long.class);
            Root<PostContent> contentRoot = contentQuery.from(PostContent.class);

            contentQuery.select(contentRoot.get("id")).where(
                    criteriaBuilder.equal(contentRoot.get("post"), postRoot),
                    criteriaBuilder.or(criteriaBuilder.like(criteriaBuilder.lower(contentRoot.get("title")), searchPattern, '!'),
                            criteriaBuilder.like(criteriaBuilder.lower(contentRoot.get("content")), searchPattern, '!')));
            return criteriaBuilder.exists(contentQuery);
        };
    }

    /** Chỉ áp dụng ORDER BY cho criteriaQuery lấy dữ liệu, bỏ qua criteriaQuery count. */
    private Specification<Post> ordered(boolean sortPinnedFirst, boolean sortByPopularity, LocalDateTime rankedAt) {
        return (postRoot, criteriaQuery, criteriaBuilder) -> {
            if (criteriaQuery.getResultType() == Long.class) return null;

            List<Order> sortOrders = new ArrayList<>();
            if (sortPinnedFirst) sortOrders.add(criteriaBuilder.desc(postRoot.get("isPinned")));
            if (sortByPopularity || rankedAt != null) {
                Subquery<Long> voteScoreQuery = criteriaQuery.subquery(Long.class);
                Root<PostVote> voteRoot = voteScoreQuery.from(PostVote.class);
                voteScoreQuery.select(criteriaBuilder.coalesce(criteriaBuilder.sum(criteriaBuilder.<Long>selectCase()
                        .when(criteriaBuilder.equal(voteRoot.get("voteType"), VoteType.UP), 1L)
                        .otherwise(-1L)), 0L)).where(criteriaBuilder.equal(voteRoot.get("post"), postRoot));
                if (rankedAt == null) {
                    sortOrders.add(criteriaBuilder.desc(voteScoreQuery));
                } else {
                    sortOrders.add(criteriaBuilder.desc(TrendingScore.expression(
                            criteriaBuilder, voteScoreQuery, postRoot.get("createdAt"), rankedAt)));
                    Subquery<Long> commentCount = criteriaQuery.subquery(Long.class);
                    Root<Comment> comment = commentCount.from(Comment.class);
                    commentCount.select(criteriaBuilder.count(comment)).where(
                            criteriaBuilder.equal(comment.get("post"), postRoot),
                            criteriaBuilder.equal(comment.get("status"), CommentStatus.VISIBLE));
                    sortOrders.add(criteriaBuilder.desc(criteriaBuilder.<Long>selectCase()
                            .when(criteriaBuilder.gt(voteScoreQuery, 0L), commentCount)
                            .otherwise(0L)));
                }
            }
            sortOrders.add(criteriaBuilder.desc(postRoot.get("createdAt")));
            sortOrders.add(criteriaBuilder.desc(postRoot.get("id")));
            criteriaQuery.orderBy(sortOrders);
            return null;
        };
    }

    /** Escape ký tự đặc biệt của LIKE (dùng '!' làm escape char). */
    private static String likePattern(String searchKeyword) {
        String escapedKeyword = searchKeyword.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escapedKeyword + "%";
    }

    private Specification<Post> savedBy(User user) {
        return (root, query, cb) -> {
            Subquery<Long> saves = query.subquery(Long.class);
            Root<PostSave> saved = saves.from(PostSave.class);
            saves.select(saved.get("id")).where(cb.equal(saved.get("post"), root),
                    cb.equal(saved.get("user").get("id"), user.getId()));
            if (query.getResultType() != Long.class) {
                Subquery<LocalDateTime> savedAt = query.subquery(LocalDateTime.class);
                Root<PostSave> savedEntry = savedAt.from(PostSave.class);
                savedAt.select(savedEntry.get("createdAt")).where(cb.equal(savedEntry.get("post"), root),
                        cb.equal(savedEntry.get("user").get("id"), user.getId()));
                query.orderBy(cb.desc(savedAt), cb.desc(saves));
            }
            return cb.exists(saves);
        };
    }
}
