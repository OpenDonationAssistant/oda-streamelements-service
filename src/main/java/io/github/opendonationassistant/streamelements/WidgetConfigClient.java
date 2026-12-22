package io.github.opendonationassistant.streamelements;

import io.github.opendonationassistant.events.widget.Widget;
import io.github.opendonationassistant.events.widget.WidgetRPC.WidgetConfigRequest;
import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;
import io.micronaut.rabbitmq.annotation.RabbitProperty;
import java.util.List;

@RabbitClient("rpc")
@RabbitProperty(name = "replyTo", value = "amq.rabbitmq.reply-to")
public interface WidgetConfigClient {
  String QUEUE_NAME = "widget.config-request";

  @Binding(QUEUE_NAME)
  List<Widget> request(WidgetConfigRequest request);
}
