package com.discuss.discuss.controller.comment;

import com.discuss.discuss.dto.comment.*;
import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.dto.post.VoteRequestDTO;
import com.discuss.discuss.service.comment.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/comments")
public class CommentController {
    private final CommentService commentService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CommentResponseDTO> createComment(@Valid @RequestBody CreateCommentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.createComment(request));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommentResponseDTO> createWithImages(
            @Valid @RequestPart("comment") CreateCommentRequestDTO request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(request, files == null ? List.of() : files));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CommentResponseDTO> updateComment(@PathVariable @Positive Long id,
            @Valid @RequestBody UpdateCommentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(commentService.updateComment(id, request));
    }

    @PutMapping("/{id}/vote")
    public ResponseEntity<CommentResponseDTO> vote(@PathVariable @Positive Long id,
            @Valid @RequestBody VoteRequestDTO request) {
        return ResponseEntity.ok(commentService.vote(id, request.type()));
    }

    @DeleteMapping("/{id}/vote")
    public ResponseEntity<CommentResponseDTO> removeVote(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(commentService.vote(id, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteComment(@PathVariable @Positive Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok().body(new ApiResponse("Comment deleted successfully"));
    }
}
