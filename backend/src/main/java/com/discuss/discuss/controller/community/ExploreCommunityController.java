package com.discuss.discuss.controller.community;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.community.CommunityPreviewResponseDTO;
import com.discuss.discuss.entity.Community;
import com.discuss.discuss.service.community.CommunityService;
import com.turkraft.springfilter.boot.Filter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ExploreCommunityController {

    private final CommunityService communityService;

    /** Retrieves communities by category slug. */
    @GetMapping("/categories/{slug}/communities")
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> getCommunitiesByCategory(
            @PathVariable String slug,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(communityService.getCommunitiesByCategorySlug(slug, pageable));
    }

    /** Lists or searches communities through the optional filter specification. */
    @GetMapping("/communities")
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> listCommunities(
            @Filter Specification<Community> filterSpec,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        if (filterSpec == null) {
            return ResponseEntity.ok(communityService.getAllCommunities(pageable));
        }
        return ResponseEntity.ok(communityService.getAllCommunitiesWithSpec(filterSpec, pageable));
    }
}
