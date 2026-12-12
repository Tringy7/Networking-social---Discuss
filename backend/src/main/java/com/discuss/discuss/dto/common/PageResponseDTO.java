package com.discuss.discuss.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponseDTO<T> {

    private List<T> content;

    private int page;
    private int size;

    private long totalElements;
    private int totalPages;

    private boolean first;
    private boolean last;
    private boolean empty;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private PersonalizedFeedState personalizedFeedState;

    public record PersonalizedFeedState(long since, long until, int joinedOffset, int outsideOffset,
                                       boolean joinedDone, boolean outsideDone) {}
}
