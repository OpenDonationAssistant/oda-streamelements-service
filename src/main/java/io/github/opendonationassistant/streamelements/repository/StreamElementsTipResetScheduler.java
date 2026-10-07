package io.github.opendonationassistant.streamelements.repository;

import io.micronaut.scheduling.annotation.Scheduled;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class StreamElementsTipResetScheduler {

  private final StreamElementsDataRepository repository;

  @Inject
  public StreamElementsTipResetScheduler(
    StreamElementsDataRepository repository
  ) {
    this.repository = repository;
  }

  public void resetWeek() {
    repository
      .findAll()
      .forEach((recipientId, data) -> {
        if (data.tipWeek().amount() != 0L) {
          repository.update(
            recipientId,
            data.withTipWeek(new StreamElementsData.Tip("", 0L))
          );
        }
      });
  }

  public void resetMonth() {
    repository
      .findAll()
      .forEach((recipientId, data) -> {
        if (data.tipMonth().amount() != 0L) {
          repository.update(
            recipientId,
            data.withTipMonth(new StreamElementsData.Tip("", 0L))
          );
        }
      });
  }

  @Scheduled(cron = "0 0 0 * * MON", zoneId = "UTC")
  public void scheduledResetWeek() {
    resetWeek();
  }

  @Scheduled(cron = "0 0 0 1 * *", zoneId = "UTC")
  public void scheduledResetMonth() {
    resetMonth();
  }
}
