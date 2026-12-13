package com.discuss.discuss.dto.comment;

import jakarta.validation.constraints.*;
import java.util.List;

public record UpdateCommentRequestDTO(
        @Size(max = 10000) String content,
        List<Long> removeAttachmentIds
) {
    public UpdateCommentRequestDTO(String content) {
        this(content, null);
    }
}
