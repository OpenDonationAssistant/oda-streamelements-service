package io.github.opendonationassistant.streamelements.view;

import io.github.opendonationassistant.commons.micronaut.BaseController;
import io.github.opendonationassistant.streamelements.overlay.InvalidOverlayUrlException;
import io.github.opendonationassistant.streamelements.overlay.OverlayWidgetImportResult;
import io.github.opendonationassistant.streamelements.overlay.OverlayWidgetImporter;
import io.github.opendonationassistant.streamelements.overlay.StreamElementsOverlayClient;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Inject;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

@Controller
public class StreamElementsImportOverlayController extends BaseController {

  private final StreamElementsOverlayClient client;
  private final OverlayWidgetImporter importer;

  @Inject
  public StreamElementsImportOverlayController(
    StreamElementsOverlayClient client,
    OverlayWidgetImporter importer
  ) {
    this.client = client;
    this.importer = importer;
  }

  @Post("/streamelements/import-overlay")
  @Secured(SecurityRule.IS_AUTHENTICATED)
  public CompletableFuture<HttpResponse<OverlayWidgetImportResult>> importOverlay(
    @Body ImportOverlayRequest request,
    Authentication auth
  ) {
    var ownerId = getOwnerId(auth);
    if (ownerId.isEmpty()) {
      return CompletableFuture.completedFuture(
        HttpResponse.<OverlayWidgetImportResult>unauthorized()
      );
    }
    final CompletableFuture<String> overlay;
    try {
      overlay = client.fetchOverlay(
        request.url(),
        ownerId.get(),
        request.tokenId()
      );
    } catch (RuntimeException exception) {
      return CompletableFuture.completedFuture(failure(exception));
    }
    return overlay
      .thenCompose(json ->
        importer.createWidget(json, ownerId.get(), request.tokenId())
      )
      .handle((result, error) -> {
        if (error == null) {
          return HttpResponse.ok(result);
        }
        var cause = unwrap(error);
        if (cause instanceof RuntimeException runtimeException) {
          return failure(runtimeException);
        }
        if (cause instanceof Error fatal) {
          throw fatal;
        }
        throw new CompletionException(cause);
      });
  }

  private HttpResponse<OverlayWidgetImportResult> failure(
    RuntimeException cause
  ) {
    if (cause instanceof InvalidOverlayUrlException) {
      return HttpResponse.<OverlayWidgetImportResult>badRequest();
    }
    if (cause instanceof StreamElementsOverlayClient.SeTokenUnavailableException) {
      return HttpResponse.<OverlayWidgetImportResult>unauthorized();
    }
    return HttpResponse.<OverlayWidgetImportResult>status(
      HttpStatus.BAD_GATEWAY
    );
  }

  private static Throwable unwrap(Throwable error) {
    var cause = error;
    while (
      (cause instanceof CompletionException ||
        cause instanceof ExecutionException) &&
      cause.getCause() != null
    ) {
      cause = cause.getCause();
    }
    return cause;
  }

  @Serdeable
  public record ImportOverlayRequest(String url, String tokenId) {}
}
