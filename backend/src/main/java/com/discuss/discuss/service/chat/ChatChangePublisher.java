package com.discuss.discuss.service.chat;

import com.discuss.discuss.entity.ChatRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
class ChatChangePublisher {
    private final ApplicationEventPublisher events;

    public void publishConversationChange(ChatRequest request) {
        publishChatEvent(request, "chat");
    }

    public void messageSent(ChatRequest request) {
        publishChatEvent(request, "chat-message");
    }

    public void read(ChatRequest request) {
        publishChatEvent(request, "chat-read");
    }

    private void publishChatEvent(ChatRequest request, String event) {
        events.publishEvent(new ChatUpdates.Changed(
                Set.of(request.getSenderId(), request.getRecipientId()), request.getConversationId(), event));
    }

    public void publishConversationChange(long actor, long id) {
        events.publishEvent(new ChatUpdates.Changed(Set.of(actor), id));
    }
}
