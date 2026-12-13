package com.discuss.discuss.service.post;

import com.discuss.discuss.exception.post.PostErrorCode;
import com.discuss.discuss.exception.post.PostException;
import com.discuss.discuss.service.post.PostMarkdown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;

class PostMarkdownTest {
    @ParameterizedTest
    @NullAndEmptySource
    void imageKeysReturnsEmptyForMissingContent(String content) {
        assertThat(PostMarkdown.imageKeys(content)).isEmpty();
    }

    @Test
    void imageKeysDeduplicatesManagedKeysInFirstAppearanceOrder() {
        assertThat(PostMarkdown.imageKeys("post-image:posts/a.webp post-image:posts/b.webp post-image:posts/a.webp"))
                .containsExactly("posts/a.webp", "posts/b.webp");
    }

    @Test
    void imageKeysIgnoresOrdinaryRemoteImageUrls() {
        assertThat(PostMarkdown.imageKeys("![image](https://example.test/image.png)")).isEmpty();
    }

    @Test
    void imageKeysAcceptsTwentyDistinctImages() {
        assertThat(PostMarkdown.imageKeys(images(20))).hasSize(20);
    }

    @Test
    void imageKeysRejectsTwentyOneDistinctImages() {
        assertThatExceptionOfType(PostException.class).isThrownBy(() -> PostMarkdown.imageKeys(images(21)))
                .extracting(PostException::getError).isEqualTo(PostErrorCode.TOO_MANY_MEDIA);
    }

    @Test
    void replaceImageKeysPreservesNullContent() {
        assertThat(PostMarkdown.replaceImageKeys(null, Map.of())).isNull();
    }

    @Test
    void replaceImageKeysChangesOnlyMappedTokensAndPreservesSurroundingMarkdown() {
        assertThat(PostMarkdown.replaceImageKeys("# Title\n![a](post-image:old/a) post-image:keep/b",
                Map.of("old/a", "new/a"))).isEqualTo("# Title\n![a](post-image:new/a) post-image:keep/b");
    }

    @Test
    void replaceImageKeysTreatsReplacementMetacharactersLiterally() {
        assertThat(PostMarkdown.replaceImageKeys("post-image:old", Map.of("old", "price$1\\image")))
                .isEqualTo("post-image:price$1\\image");
    }

    private String images(int count) {
        return IntStream.range(0, count).mapToObj(i -> "post-image:posts/" + i + ".webp")
                .collect(Collectors.joining(" "));
    }
}
