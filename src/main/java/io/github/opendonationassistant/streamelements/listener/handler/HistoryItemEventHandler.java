package io.github.opendonationassistant.streamelements.listener.handler;

import io.github.opendonationassistant.events.AbstractMessageHandler;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.github.opendonationassistant.streamelements.repository.StreamElementsSessionRepository;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.validation.Validated;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Optional;

@Singleton
@Validated
public class HistoryItemEventHandler
  extends AbstractMessageHandler<HistoryItemEvent> {

  private final StreamElementsSessionRepository repository;

  @Inject
  public HistoryItemEventHandler(
    ObjectMapper mapper,
    StreamElementsSessionRepository repository
  ) {
    super(mapper);
    this.repository = repository;
  }

  @Override
  public void handle(@Valid HistoryItemEvent event) throws IOException {
    if (!"payment".equals(event.type())) {
      return;
    }
    var nickname = event.nickname();
    if (nickname == null) {
      return;
    }
    var amount = event.amount();
    if (amount == null) {
      return;
    }
    var message = event.message();
    var session = repository.getSession(event.recipientId()).join();
    if (session.isEmpty()) {
      return;
    }
    session
      .get()
      .setTipsLatest(nickname, amount, Optional.ofNullable(message).orElse(""));
  }
}
