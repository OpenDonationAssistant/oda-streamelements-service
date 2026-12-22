package io.github.opendonationassistant.streamelements;

import io.github.opendonationassistant.commons.logging.ODALogger;
import io.github.opendonationassistant.events.streamelements.StreamElementsEvent;
import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Singleton
public class WidgetFacade {

  private final ODALogger log = new ODALogger(this);
  private final WidgetEventSender sender;
  private final ObjectMapper mapper;

  @Inject
  public WidgetFacade(WidgetEventSender sender, ObjectMapper mapper) {
    this.sender = sender;
    this.mapper = mapper;
  }

  public CompletableFuture<Void> sendEvent(
    String recipientId,
    StreamElementsEvent event
  ) {
    log.debug(
      "Send message to UI",
      Map.of("recipientId", recipientId, "message", event)
    );

    try {
      return sender.sendEvent(
        "%s.streamelements".formatted(recipientId),
        this.mapper.writeValueAsBytes(event)
      );
    } catch (IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  @RabbitClient("amq.topic")
  public interface WidgetEventSender {
    CompletableFuture<Void> sendEvent(@Binding String binding, byte[] message);
  }
}
