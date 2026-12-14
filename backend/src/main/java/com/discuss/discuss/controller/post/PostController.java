package com.discuss.discuss.controller.post;

import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.post.*;
import com.discuss.discuss.service.post.PostQueryService;
import com.discuss.discuss.service.post.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final PostQueryService postQueryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PostResponseDTO> createPost(@Valid @RequestBody CreatePostRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request, List.of()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponseDTO> createPostWithImages(
            @Valid @RequestPart("post") CreatePostRequestDTO request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request, files == null ? List.of() : files));
    }

    @PutMapping("/{id}/vote")
    public ResponseEntity<PostResponseDTO> vote(@PathVariable Long id, @Valid @RequestBody VoteRequestDTO request) {
        return ResponseEntity.ok(postService.vote(id, request.type()));
    }

    @DeleteMapping("/{id}/vote")
    public ResponseEntity<PostResponseDTO> removeVote(@PathVariable Long id) {
        return ResponseEntity.ok(postService.vote(id, null));
    }

    @PutMapping("/{id}/save")
    public ResponseEntity<PostResponseDTO> bookmarkPost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.savePost(id, true));
    }

    @DeleteMapping("/{id}/save")
    public ResponseEntity<PostResponseDTO> removePostBookmark(@PathVariable Long id) {
        return ResponseEntity.ok(postService.savePost(id, false));
    }

    @PutMapping("/{id}/pin")
    public ResponseEntity<Void> pin(@PathVariable @Positive Long id) {
        postService.setPinned(id, true);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/pin")
    public ResponseEntity<Void> unpin(@PathVariable @Positive Long id) {
        postService.setPinned(id, false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/saved")
    public ResponseEntity<PageResponseDTO<PostResponseDTO>> saved(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(name = "q", required = false) @Size(max = 200) String search) {
        return ResponseEntity.ok(postQueryService.listSaved(page, size, search == null ? null : search.trim()));
    }

    @GetMapping("/trash")
    public ResponseEntity<PageResponseDTO<TrashedPostResponseDTO>> trash(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(postQueryService.listTrash(page, size));
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<PostResponseDTO> restorePost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.restorePost(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDTO> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(postQueryService.getPost(id));
    }

    /**
     * Full editable document replacement; community is immutable; Markdown,
     * type, link and media are replaced together.
     */
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PostResponseDTO> updatePost(@PathVariable Long id, @Valid @RequestBody CreatePostRequestDTO request) {
        return ResponseEntity.ok(postService.updatePost(id, request, List.of()));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponseDTO> updatePostWithImages(@PathVariable Long id,
            @Valid @RequestPart("post") CreatePostRequestDTO request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.ok(postService.updatePost(id, request, files == null ? List.of() : files));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok().body(new ApiResponse("Post deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<PostResponseDTO>> listPosts(
            @RequestParam(defaultValue = "for-you") @Pattern(regexp = "for-you|latest|popular|trending") String tab,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) @Size(max = 200) String q,
            @RequestParam(required = false) Long seed,
            @RequestParam(required = false) Long feedSince,
            @RequestParam(required = false) Long feedUntil,
            @RequestParam(required = false, defaultValue = "0") @Min(0) Integer joinedOffset,
            @RequestParam(required = false, defaultValue = "0") @Min(0) Integer outsideOffset,
            @RequestParam(required = false, defaultValue = "false") Boolean joinedDone,
            @RequestParam(required = false, defaultValue = "false") Boolean outsideDone) {
        PageResponseDTO.PersonalizedFeedState state = feedSince == null || feedUntil == null ? null
                : new PageResponseDTO.PersonalizedFeedState(feedSince, feedUntil, joinedOffset, outsideOffset,
                        joinedDone, outsideDone);
        return ResponseEntity.ok(postQueryService.listPosts(null, null, tab, page, size, q, seed, state));
    }
}
