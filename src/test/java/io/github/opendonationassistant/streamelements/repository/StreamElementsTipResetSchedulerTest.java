package io.github.opendonationassistant.streamelements.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.opendonationassistant.streamelements.repository.StreamElementsData.Tip;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StreamElementsTipResetSchedulerTest {

  @Test
  void resetWeek_shouldZeroOnlyNonZeroTipWeek() {
    // Arrange: real repository seeded with non-zero and already-zero counters.
    var repository = new StreamElementsDataRepository(new HashMap<>());
    var weekNonZero = StreamElementsData.empty()
      .withTipWeek(new Tip("", 500L));
    var monthNonZero = StreamElementsData.empty()
      .withTipMonth(new Tip("", 250L));
    var bothNonZero = StreamElementsData.empty()
      .withTipSession(new Tip("", 1000L))
      .withTipWeek(new Tip("", 750L))
      .withTipMonth(new Tip("", 300L));
    var alreadyZero = StreamElementsData.empty();
    repository.update("week-non-zero", weekNonZero);
    repository.update("month-non-zero", monthNonZero);
    repository.update("both-non-zero", bothNonZero);
    repository.update("already-zero", alreadyZero);
    var scheduler = new StreamElementsTipResetScheduler(repository);

    // Act
    scheduler.resetWeek();

    // Assert: tipWeek zeroed, every other counter untouched.
    var week = repository.get("week-non-zero").orElseThrow();
    assertEquals(0L, week.tipWeek().amount());
    assertEquals(0L, week.tipMonth().amount());

    var month = repository.get("month-non-zero").orElseThrow();
    assertEquals(0L, month.tipWeek().amount());
    assertEquals(250L, month.tipMonth().amount());

    var both = repository.get("both-non-zero").orElseThrow();
    assertEquals(0L, both.tipWeek().amount());
    assertEquals(300L, both.tipMonth().amount());
    assertEquals(1000L, both.tipSession().amount());

    // Skipped recipients keep their original data instance (never re-saved).
    assertSame(alreadyZero, repository.get("already-zero").orElseThrow());
    assertSame(monthNonZero, repository.get("month-non-zero").orElseThrow());
  }

  @Test
  void resetMonth_shouldZeroOnlyNonZeroTipMonth() {
    // Arrange: real repository seeded with non-zero and already-zero counters.
    var repository = new StreamElementsDataRepository(new HashMap<>());
    var weekNonZero = StreamElementsData.empty()
      .withTipWeek(new Tip("", 500L));
    var monthNonZero = StreamElementsData.empty()
      .withTipMonth(new Tip("", 250L));
    var bothNonZero = StreamElementsData.empty()
      .withTipSession(new Tip("", 1000L))
      .withTipWeek(new Tip("", 750L))
      .withTipMonth(new Tip("", 300L));
    var alreadyZero = StreamElementsData.empty();
    repository.update("week-non-zero", weekNonZero);
    repository.update("month-non-zero", monthNonZero);
    repository.update("both-non-zero", bothNonZero);
    repository.update("already-zero", alreadyZero);
    var scheduler = new StreamElementsTipResetScheduler(repository);

    // Act
    scheduler.resetMonth();

    // Assert: tipMonth zeroed, every other counter untouched.
    var week = repository.get("week-non-zero").orElseThrow();
    assertEquals(500L, week.tipWeek().amount());
    assertEquals(0L, week.tipMonth().amount());

    var month = repository.get("month-non-zero").orElseThrow();
    assertEquals(0L, month.tipMonth().amount());

    var both = repository.get("both-non-zero").orElseThrow();
    assertEquals(750L, both.tipWeek().amount());
    assertEquals(0L, both.tipMonth().amount());
    assertEquals(1000L, both.tipSession().amount());

    // Skipped recipients keep their original data instance (never re-saved).
    assertSame(alreadyZero, repository.get("already-zero").orElseThrow());
    assertSame(weekNonZero, repository.get("week-non-zero").orElseThrow());
  }

  @Test
  void resetWeek_shouldSkipAlreadyZeroRecipients() {
    // Arrange: mock repository so we can assert writes never happen.
    var repository = mock(StreamElementsDataRepository.class);
    when(repository.findAll()).thenReturn(
      Map.of(
        "zero-week",
        StreamElementsData.empty(),
        "zero-week-non-zero-month",
        StreamElementsData.empty().withTipMonth(new Tip("", 300L))
      )
    );
    var scheduler = new StreamElementsTipResetScheduler(repository);

    // Act
    scheduler.resetWeek();

    // Assert
    verify(repository, never()).update(eq("zero-week"), any());
    verify(repository, never()).update(
      eq("zero-week-non-zero-month"),
      any()
    );
  }

  @Test
  void resetMonth_shouldSkipAlreadyZeroRecipients() {
    // Arrange: mock repository so we can assert writes never happen.
    var repository = mock(StreamElementsDataRepository.class);
    when(repository.findAll()).thenReturn(
      Map.of(
        "zero-month",
        StreamElementsData.empty(),
        "zero-month-non-zero-week",
        StreamElementsData.empty().withTipWeek(new Tip("", 300L))
      )
    );
    var scheduler = new StreamElementsTipResetScheduler(repository);

    // Act
    scheduler.resetMonth();

    // Assert
    verify(repository, never()).update(eq("zero-month"), any());
    verify(repository, never()).update(
      eq("zero-month-non-zero-week"),
      any()
    );
  }
}
