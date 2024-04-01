package pj.domain

import pj.domain.DomainError.InvalidAvailability
import pj.domain.SimpleTypes.{AvailabilityPreference, IntervalDateTime}

sealed trait Interval:
  val start: IntervalDateTime
  val end: IntervalDateTime

  def precedes(b: Interval): Boolean = this.end.isBefore(b.start)

  def meets(b: Interval): Boolean = this.end.isEqual(b.start)

  def overlaps(b: Interval): Boolean = this.start.isBefore(b.start) && this.end.isBefore(b.start)

  def finishedBy(b: Interval): Boolean = this.start.isBefore(b.start) && this.end.isEqual(b.end)

  def contains(b: Interval): Boolean = this.start.isBefore(b.start) && this.end.isAfter(b.end)

  def starts(b: Interval): Boolean = this.start.isEqual(b.start) && this.end.isBefore(b.end)

  def equals(b: Interval): Boolean = this.start.isEqual(b.start) && this.end.isEqual(b.end)

  //converse
  def startedBy(b: Interval): Boolean = b.starts(this)

  def during(b: Interval): Boolean = b.contains(this)

  def finishes(b: Interval): Boolean = b.finishedBy(this)

  def overlappedBy(b: Interval): Boolean = b.overlaps(this)

  def metBy(b: Interval): Boolean = b.meets(this)

  def precededBy(b: Interval): Boolean = b.precedes(this)

final case class TimeInterval(override val start: IntervalDateTime, override val end: IntervalDateTime) extends Interval

final case class Availability(override val start: IntervalDateTime, override val end: IntervalDateTime, preference: AvailabilityPreference) extends Interval

object TimeInterval:
  private def from(start: Result[IntervalDateTime], end: Result[IntervalDateTime]): Result[TimeInterval] =
    for {
      start <- start
      end <- end
      timeInterval <-
        if (start.isBefore(end)) Right(TimeInterval(start, end))
        else Left(???)
    } yield timeInterval

object Availability:
  def from(start: Result[IntervalDateTime], end: Result[IntervalDateTime], preference: Result[AvailabilityPreference]): Result[Availability] =
    for {
      start <- start
      end <- end
      preference <- preference
      availability <-
        if (start.isBefore(end)) Right(Availability(start, end, preference))
        else Left(InvalidAvailability("start datetime not before end datetime"))
    } yield availability