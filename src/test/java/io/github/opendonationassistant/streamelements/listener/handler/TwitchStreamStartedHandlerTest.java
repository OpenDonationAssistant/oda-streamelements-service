package io.github.opendonationassistant.streamelements.listener.handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.opendonationassistant.events.twitch.events.TwitchStreamStartedEvent;
import io.github.opendonationassistant.streamelements.repository.StreamElementsSession;
import io.github.opendonationassistant.streamelements.repository.StreamElementsSessionRepository;
import io.micronaut.serde.ObjectMapper;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class TwitchStreamStartedHandlerTest {

  private final StreamElementsSessionRepository repository = mock(
    StreamElementsSessionRepository.class
  );
  private final StreamElementsSession session = mock(
    StreamElementsSession.class
  );
  private final TwitchStreamStartedHandler handler =
    new TwitchStreamStartedHandler(ObjectMapper.getDefault(), repository);

  @Test
  void handle_shouldResetSessionOnStreamStart() throws Exception {
    givenSession("recipient-1");

    handler.handle(streamStarted("recipient-1"));

    verify(session).streamStarted();
  }

  @Test
  void handle_shouldIgnoreMissingRecipientId() throws Exception {
    givenSession("recipient-1");

    handler.handle(streamStarted(null));

    verifyNoInteractions(session);
  }

  @Test
  void handle_shouldIgnoreMissingSession() throws Exception {
    when(repository.getSession(any())).thenReturn(
      CompletableFuture.completedFuture(Optional.empty())
    );

    handler.handle(streamStarted("recipient-1"));

    verifyNoInteractions(session);
  }

  @SuppressWarnings("NullAway")
  private static TwitchStreamStartedEvent streamStarted(
    @Nullable String recipientId
  ) {
    return new TwitchStreamStartedEvent("id-1", recipientId, "thumbnail");
  }

  private void givenSession(String recipientId) {
    when(repository.getSession(recipientId)).thenReturn(
      CompletableFuture.completedFuture(Optional.of(session))
    );
  }
}
