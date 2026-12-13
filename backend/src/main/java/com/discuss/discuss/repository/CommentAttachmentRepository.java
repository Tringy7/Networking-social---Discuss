package com.discuss.discuss.repository;
import com.discuss.discuss.entity.CommentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
public interface CommentAttachmentRepository extends JpaRepository<CommentAttachment, Long> {
    List<CommentAttachment> findByCommentIdOrderByIdAsc(Long commentId);
    void deleteByCommentIdIn(Collection<Long> commentIds);
    void deleteByCommentIdAndIdIn(Long commentId, Collection<Long> ids);
    long countByCommentId(Long commentId);
}
