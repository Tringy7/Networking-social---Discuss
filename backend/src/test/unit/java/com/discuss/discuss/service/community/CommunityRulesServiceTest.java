package com.discuss.discuss.service.community;

import com.discuss.discuss.service.community.CommunityRulesService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CommunityRulesServiceTest {
    private final CommunityRulesService rules = new CommunityRulesService();

    @Test
    void getDefaultRulesProvidesNonemptyNormalizedMarkdown() {
        assertThat(rules.getDefaultRules()).isNotBlank().doesNotContain("\r", "\uFEFF");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\r\n\t", "\uFEFF"})
    void resolveUsesDefaultForMissingOrBlankRules(String input) {
        assertThat(rules.resolve(input)).isEqualTo(rules.getDefaultRules());
    }

    @Test
    void resolveNormalizesTransportArtifactsAndPreservesMarkdownWhitespace() {
        assertThat(rules.resolve("\uFEFF# Rules\r\n    code  \rnext\n"))
                .isEqualTo("# Rules\n    code  \nnext\n");
    }

    @Test
    void resolvePreservesAnEmbeddedByteOrderMark() {
        assertThat(rules.resolve("text\uFEFFtext")).isEqualTo("text\uFEFFtext");
    }
}
