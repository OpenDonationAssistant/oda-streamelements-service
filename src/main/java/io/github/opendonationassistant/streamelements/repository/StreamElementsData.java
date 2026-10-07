package io.github.opendonationassistant.streamelements.repository;

import io.micronaut.serde.annotation.Serdeable;
import org.jspecify.annotations.Nullable;

@Serdeable
public record StreamElementsData(
  Tip tipGoal,
  Tip tipLatest,
  Tip tipSession,
  Tip tipWeek,
  Tip tipMonth,
  @Nullable Follower followerLatest,
  @Nullable Subscriber subscriberLatest,
  @Nullable Raid raidLatest
) {
  public StreamElementsData withTipGoal(Tip tipGoal) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withTipLatest(Tip tipLatest) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withTipSession(Tip tipSession) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withTipWeek(Tip tipWeek) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withTipMonth(Tip tipMonth) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withFollowerLatest(Follower followerLatest) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withSubscriberLatest(Subscriber subscriberLatest) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }
  public StreamElementsData withRaidLatest(Raid raidLatest) {
    return new StreamElementsData(
      tipGoal,
      tipLatest,
      tipSession,
      tipWeek,
      tipMonth,
      followerLatest,
      subscriberLatest,
      raidLatest
    );
  }

  public static StreamElementsData empty() {
    return new StreamElementsData(
      new Tip("", 0L),
      new Tip("", 0L),
      new Tip("", 0L),
      new Tip("", 0L),
      new Tip("", 0L),
      null,
      null,
      null
    );
  }

  @Serdeable
  public static record Tip(String name, Long amount) {}

  @Serdeable
  public static record Follower(String name) {}

  @Serdeable
  public static record Subscriber(
    String name,
    @Nullable String tier,
    @Nullable String message,
    @Nullable Integer cumulativeMonths,
    @Nullable Integer totalMonths,
    @Nullable Integer streakMonths
  ) {}

  @Serdeable
  public static record Raid(String name, @Nullable Integer viewerCount) {}
}
