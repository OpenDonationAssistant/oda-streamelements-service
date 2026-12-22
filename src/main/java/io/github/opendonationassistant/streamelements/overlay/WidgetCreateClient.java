package io.github.opendonationassistant.streamelements.overlay;

import io.github.opendonationassistant.events.widget.WidgetDto;
import io.github.opendonationassistant.events.widget.WidgetRPC.CreateWidgetRequest;
import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;
import io.micronaut.rabbitmq.annotation.RabbitProperty;

/**
 * RPC client for oda-widgets-service `CreateWidgetRequestHandler`
 * (`widget.create-request` on the `rpc` exchange). Creates an empty widget and
 * replies with its id; config is applied afterwards via
 * {@code WidgetCommandSender}.
 */
@RabbitClient("rpc")
@RabbitProperty(name = "replyTo", value = "amq.rabbitmq.reply-to")
public interface WidgetCreateClient {
  String QUEUE_NAME = "widget.create-request";

  @Binding(QUEUE_NAME)
  WidgetDto create(CreateWidgetRequest request);
}
