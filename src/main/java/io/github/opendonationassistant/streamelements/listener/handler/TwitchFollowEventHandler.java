package io.github.opendonationassistant.streamelements.listener.handler;

import io.github.opendonationassistant.events.AbstractMessageHandler;
import io.github.opendonationassistant.events.twitch.events.TwitchChannelFollowEvent;
import io.github.opendonationassistant.streamelements.repository.StreamElementsSessionRepository;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.validation.Validated;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import java.io.IOException;

@Singleton
@Validated
public class TwitchFollowEventHandler
  extends AbstractMessageHandler<TwitchChannelFollowEvent> {

  private final StreamElementsSessionRepository repository;

  @Inject
  public TwitchFollowEventHandler(
    ObjectMapper mapper,
    StreamElementsSessionRepository repository
  ) {
    super(mapper);
    this.repository = repository;
  }

  @Override
  public void handle(@Valid TwitchChannelFollowEvent event) throws IOException {
    final var recipientId = event.recipientId();
    if (recipientId == null) {
      return;
    }
    var username = event.username();
    if (username == null) {
      return;
    }
    var session = repository.getSession(recipientId).join();
    if (session.isEmpty()) {
      return;
    }
    session.get().setFollowLatest(username);
  }
}
