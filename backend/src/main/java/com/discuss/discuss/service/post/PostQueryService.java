package com.discuss.discuss.service.post;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.post.PostResponseDTO;
import com.discuss.discuss.dto.post.TrashedPostResponseDTO;
import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.PostStatus;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.PostRepository;
import com.discuss.discuss.service.community.CommunityAuthorizationService;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.user.UserService;
import com.discuss.discuss.utils.annotation.auth.HasRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PostQueryService {

    private final PostRepository postRepository;
    private final UserService userService;
    private final CommunitySupport communitySupport;
    private final CommunityAuthorizationService communityAuthorizationService;
    private final PostSupport postSupport;
    private final PageMapper pageMapper;
    private final PostSpecifications postSpecifications;

    @Transactional(readOnly = true)
    public PageResponseDTO<PostResponseDTO> listPosts(String communityName, String username, String tab,
            int page, int size, String searchKeyword) {
        return listPosts(communityName, username, tab, page, size, searchKeyword, null, null);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<PostResponseDTO> listPosts(String communityName, String username, String tab,
            int page, int size, String searchKeyword, Long seed,
            PageResponseDTO.PersonalizedFeedState feedState) {
        User currentUser = userService.getCurrentUserOrNull();
        Community community = resolveListCommunity(communityName, currentUser);
        if (username != null)
            userService.getActiveByUsername(username);

        if ("for-you".equals(tab) && communityName == null && username == null
                && searchKeyword == null && currentUser != null) {
            return listPersonalizedFeed(currentUser, page, seed == null ? System.currentTimeMillis() : seed, feedState);
        }

        Specification<Post> specification = postSpecifications.buildFeedSpecification(
                currentUser, community, username, tab, searchKeyword);

        return findPostResponses(specification, PageRequest.of(page, size), currentUser);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<PostResponseDTO> listPersonalizedFeed(User user, int page, long seed,
            PageResponseDTO.PersonalizedFeedState previousState) {
        long now = System.currentTimeMillis();
        PageResponseDTO.PersonalizedFeedState state = previousState == null
                ? new PageResponseDTO.PersonalizedFeedState(now - 86_400_000L, now, 0, 0, false, false)
                : previousState;
        LocalDateTime since = LocalDateTime.ofInstant(Instant.ofEpochMilli(state.since()), ZoneId.systemDefault());
        LocalDateTime until = LocalDateTime.ofInstant(Instant.ofEpochMilli(state.until()), ZoneId.systemDefault());
        var randomPage = postRepository.findAll(postSpecifications.buildJoinedRandomFeed(user, seed, since),
                PageRequest.of(page, 10));
        List<Post> randomCandidates = randomPage.getContent();
        List<Post> selected = new ArrayList<>(randomCandidates.subList(0, Math.min(5, randomCandidates.size())));
        boolean moreCandidates = randomPage.hasNext();
        Set<Long> selectedIds = new HashSet<>();
        selected.forEach(post -> selectedIds.add(post.getId()));

        var freshJoined = state.joinedDone()
                ? org.springframework.data.domain.Page.<Post>empty(PageRequest.of(0, 3))
                : postRepository.findAll(postSpecifications.buildJoinedRecentFeed(user, since, until),
                        PageRequest.of(state.joinedOffset() / 3, 3));
        var freshOutside = state.outsideDone()
                ? org.springframework.data.domain.Page.<Post>empty(PageRequest.of(0, 2))
                : postRepository.findAll(postSpecifications.buildPublicOutsideJoinedRecentFeed(user, since, until),
                        PageRequest.of(state.outsideOffset() / 2, 2));
        moreCandidates |= freshJoined.hasNext() || freshOutside.hasNext();
        selected.addAll(0, freshOutside.getContent());
        selected.addAll(0, freshJoined.getContent());
        freshJoined.getContent().forEach(post -> selectedIds.add(post.getId()));
        freshOutside.getContent().forEach(post -> selectedIds.add(post.getId()));
        int joinedOffset = state.joinedOffset() + freshJoined.getContent().size();
        int outsideOffset = state.outsideOffset() + freshOutside.getContent().size();
        boolean joinedDone = state.joinedDone() || !freshJoined.hasNext();
        boolean outsideDone = state.outsideDone() || !freshOutside.hasNext();

        if (selected.size() < 10) {
            for (Post post : randomCandidates.subList(Math.min(5, randomCandidates.size()), randomCandidates.size())) {
                if (selected.size() >= 10)
                    break;
                if (selectedIds.add(post.getId()))
                    selected.add(post);
            }
        }
        if (selected.size() < 10) {
            var visibleFill = postRepository.findAll(
                    postSpecifications.buildVisibleFillFeed(user, selectedIds),
                    PageRequest.of(page, 10 - selected.size()));
            moreCandidates |= visibleFill.hasNext();
            for (Post post : visibleFill.getContent())
                if (selectedIds.add(post.getId()))
                    selected.add(post);
        }

        // Mix the 3-2-5 batch so newly created posts are interspersed rather than
        // always pinned to the top.
        java.util.Collections.shuffle(selected, new java.util.Random(seed ^ (page * 31L)));

        List<PostResponseDTO> content = selected.stream().map(post -> postSupport.toResponse(post, user)).toList();
        long total = postRepository.count(postSpecifications.buildFeedSpecification(user, null, null, "latest", null));
        int totalPages = (int) Math.ceil(total / 10.0);
        boolean last = page + 1 >= totalPages && !moreCandidates;
        PageResponseDTO.PersonalizedFeedState nextState = joinedDone && outsideDone
                ? new PageResponseDTO.PersonalizedFeedState(state.until(), now, 0, 0, false, false)
                : new PageResponseDTO.PersonalizedFeedState(state.since(), state.until(), joinedOffset, outsideOffset,
                        joinedDone, outsideDone);
        return PageResponseDTO.<PostResponseDTO>builder().content(content).page(page).size(10)
                .totalElements(total).totalPages(totalPages)
                .first(page == 0).last(last).empty(content.isEmpty()).personalizedFeedState(nextState).build();
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<PostResponseDTO> listSaved(int page, int size, String search) {
        User user = userService.getCurrentUser();
        Specification<Post> specification = postSpecifications.buildSavedSpecification(user, search);
        return findPostResponses(specification, PageRequest.of(page, size), user);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<TrashedPostResponseDTO> listTrash(int page, int size) {
        User user = userService.getCurrentUser();

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by("deletedAt").descending()
                        .and(Sort.by("id").descending()));

        Specification<Post> specification = postSpecifications.buildTrashSpecification(user);
        Page<Post> result = postRepository.findAll(specification, pageable);

        return pageMapper.toResponse(result.map(post -> new TrashedPostResponseDTO(
                postSupport.toResponse(post, user),
                post.getDeletedAt(),
                postSupport.canRestore(post, user))));
    }

    @Transactional(readOnly = true)
    public PostResponseDTO getPost(Long id) {
        User user = userService.getCurrentUserOrNull();
        Post post = postSupport.findPublished(id);
        postSupport.requireRead(post, user);
        return postSupport.toResponse(post, user);
    }

    @HasRole("ADMIN")
    @Transactional(readOnly = true)
    public long countAll() {
        return postRepository.count();
    }

    @HasRole("ADMIN")
    @Transactional(readOnly = true)
    public PageResponseDTO<PostResponseDTO> listForAdmin(Pageable pageable,
            PostStatus status, String communityName, String search) {
        User actor = userService.getCurrentUser();
        Specification<Post> specification = postSpecifications.buildManagementSpecification(
                status, communitySupport.normalize(communityName), search);
        return findPostResponses(specification, pageable, actor);
    }

    @HasRole("ADMIN")
    @Transactional(readOnly = true)
    public PostResponseDTO getForAdmin(Long id) {
        Post post = postRepository.findById(id).orElseThrow(postSupport::notFound);
        return postSupport.toResponse(post, userService.getCurrentUser());
    }

    private PageResponseDTO<PostResponseDTO> findPostResponses(
            Specification<Post> specification, Pageable pageable, User currentUser) {
        return pageMapper.toResponse(postRepository.findAll(specification, pageable)
                .map(post -> postSupport.toResponse(post, currentUser)));
    }

    private Community resolveListCommunity(String communityName, User currentUser) {
        if (communityName == null)
            return null;
        Community community = communitySupport.getCommunityByNameAndStatusActive(communityName);
        if (community.getVisibility() == CommunityVisibility.PRIVATE) {
            if (currentUser == null)
                throw postSupport.notFound();
            communityAuthorizationService.requireMembership(community, currentUser);
        }
        return community;
    }
}
