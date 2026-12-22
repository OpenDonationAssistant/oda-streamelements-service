package io.github.opendonationassistant.streamelements.overlay;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.opendonationassistant.commons.BlockingExecutor;
import io.github.opendonationassistant.events.files.FilesCommand.UploadFileCommand;
import io.github.opendonationassistant.events.widget.WidgetCommandSender;
import io.github.opendonationassistant.events.widget.WidgetCommandSender.WidgetUpdateCommand;
import io.github.opendonationassistant.events.widget.WidgetDto;
import io.github.opendonationassistant.events.widget.WidgetRPC.CreateWidgetRequest;
import io.github.opendonationassistant.rabbit.RabbitClient;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OverlayWidgetImporterTest {

  private static final String ASSET_URL =
    "https://cdn.streamelements.com/bar.png";

  private final OverlayConverter converter = mock(OverlayConverter.class);
  private final OverlayAssets overlayAssets = new OverlayAssets(
    "https://cdn.oda.digital/files/"
  );
  private final WidgetCreateClient createClient = mock(
    WidgetCreateClient.class
  );
  private final WidgetCommandSender widgetCommandSender = mock(
    WidgetCommandSender.class
  );
  private final StreamElementsOverlayClient client = mock(
    StreamElementsOverlayClient.class
  );
  private final RabbitClient commandsFacade = mock(RabbitClient.class);
  private final ExecutorService executor =
    Executors.newSingleThreadExecutor(runnable ->
      new Thread(runnable, "importer-blocking-executor")
    );

  private final OverlayWidgetImporter importer = new OverlayWidgetImporter(
    converter,
    overlayAssets,
    createClient,
    widgetCommandSender,
    client,
    commandsFacade,
    new BlockingExecutor(executor)
  );

  @AfterEach
  void shutdownExecutor() {
    executor.close();
  }

  @Test
  void createWidget_runsTheBlockingWorkOnTheBlockingExecutor() {
    when(converter.convert("{}")).thenReturn(
      new OverlayConversion("scene", List.of(), List.of())
    );
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.completedFuture("se-token")
    );
    when(createClient.create(any())).thenReturn(createdWidget());
    var worker = new AtomicReference<String>();
    when(createClient.create(any())).thenAnswer(invocation -> {
      worker.set(Thread.currentThread().getName());
      return createdWidget();
    });

    importer.createWidget("{}", "user", "token-1").join();

    assertEquals("importer-blocking-executor", worker.get());
  }

  @Test
  void createWidget_rehostsStreamElementsAssetsThenSendsElementsCommand() {
    when(converter.convert("{}")).thenReturn(
      new OverlayConversion("scene", List.of(media(ASSET_URL)), List.of())
    );
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.completedFuture("se-token")
    );
    when(client.downloadAsset("se-token", ASSET_URL)).thenReturn(
      new byte[] { 1, 2 }
    );
    when(createClient.create(any())).thenReturn(createdWidget());

    var result = importer.createWidget("{}", "user", "token-1").join();

    var uploadCaptor = ArgumentCaptor.forClass(
      UploadFileCommand.class
    );
    verify(commandsFacade).sendCommand(uploadCaptor.capture());
    var upload = uploadCaptor.getValue();
    assertEquals("user", upload.recipientId());
    assertArrayEquals(new byte[] { 1, 2 }, upload.content());
    assertTrue(upload.filename().endsWith(".png"));

    verify(createClient).create(new CreateWidgetRequest("canvas", "user"));
    var updateCaptor = ArgumentCaptor.forClass(WidgetUpdateCommand.class);
    verify(widgetCommandSender).send(updateCaptor.capture());
    var elements = elementsOf(updateCaptor.getValue());
    assertEquals(
      "https://cdn.oda.digital/files/" + upload.filename(),
      elements.get(0).settings().get("url")
    );
    assertEquals("widget-1", result.widgetId());
  }

  @Test
  void createWidget_leavesNonStreamElementsAssetsUntouched() {
    var foreignUrl = "https://cdn.example.com/bar.png";
    when(converter.convert("{}")).thenReturn(
      new OverlayConversion("scene", List.of(media(foreignUrl)), List.of())
    );
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.completedFuture("se-token")
    );
    when(createClient.create(any())).thenReturn(createdWidget());

    importer.createWidget("{}", "user", "token-1").join();

    verifyNoInteractions(commandsFacade);
    verify(client, never()).downloadAsset(any(), any());
    var updateCaptor = ArgumentCaptor.forClass(WidgetUpdateCommand.class);
    verify(widgetCommandSender).send(updateCaptor.capture());
    assertEquals(
      foreignUrl,
      elementsOf(updateCaptor.getValue()).get(0).settings().get("url")
    );
  }

  @Test
  void createWidget_keepsOriginalUrlWhenAssetDownloadFails() {
    when(converter.convert("{}")).thenReturn(
      new OverlayConversion("scene", List.of(media(ASSET_URL)), List.of())
    );
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.completedFuture("se-token")
    );
    when(client.downloadAsset("se-token", ASSET_URL)).thenThrow(
      new IllegalStateException("download failed")
    );
    when(createClient.create(any())).thenReturn(createdWidget());

    importer.createWidget("{}", "user", "token-1").join();

    verifyNoInteractions(commandsFacade);
    var updateCaptor = ArgumentCaptor.forClass(WidgetUpdateCommand.class);
    verify(widgetCommandSender).send(updateCaptor.capture());
    assertEquals(
      ASSET_URL,
      elementsOf(updateCaptor.getValue()).get(0).settings().get("url")
    );
  }

  @Test
  void createWidget_failsWithoutSideEffectsWhenTokenIsUnavailable() {
    var tokenFailure = new StreamElementsOverlayClient.SeTokenUnavailableException(
      "no token"
    );
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.failedFuture(tokenFailure)
    );

    var error = assertThrows(
      CompletionException.class,
      () -> importer.createWidget("{}", "user", "token-1").join()
    );

    assertEquals(tokenFailure, error.getCause());
    verifyNoInteractions(converter, createClient, widgetCommandSender);
    verifyNoInteractions(commandsFacade);
  }

  @Test
  void createWidget_failsWhenConversionFails() {
    when(client.resolveToken("user", "token-1")).thenReturn(
      CompletableFuture.completedFuture("se-token")
    );
    when(converter.convert("{}")).thenThrow(
      new IllegalArgumentException("unparseable overlay json")
    );

    var error = assertThrows(
      CompletionException.class,
      () -> importer.createWidget("{}", "user", "token-1").join()
    );

    assertInstanceOf(IllegalArgumentException.class, error.getCause());
    verifyNoInteractions(createClient, widgetCommandSender, commandsFacade);
  }

  @SuppressWarnings("unchecked")
  private static List<OverlayElement> elementsOf(WidgetUpdateCommand command) {
    var value = command.patch().properties().get(0).value();
    return (List<OverlayElement>) java.util.Objects.requireNonNull(value);
  }

  private static OverlayElement media(String url) {
    var settings = new LinkedHashMap<String, Object>();
    settings.put("url", url);
    settings.put("type", "image");
    return new OverlayElement(
      "element-1",
      "BAR",
      "media",
      true,
      "root-id",
      1,
      false,
      1,
      settings,
      1
    );
  }

  private static WidgetDto createdWidget() {
    return new WidgetDto(
      "widget-1",
      "canvas",
      0,
      "canvas",
      "user",
      Map.of(),
      true,
      false,
      List.of()
    );
  }
}
