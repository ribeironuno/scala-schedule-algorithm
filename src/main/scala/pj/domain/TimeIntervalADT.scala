package pj.domain

import pj.domain.DomainError.InvalidTimeInterval
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, SchedulePreference}

sealed trait Interval:
  val start: IntervalDateTime
  val end: IntervalDateTime

// todo: perguntar se esta lógica é válida
final case class TimeInterval private(override val start: IntervalDateTime,
                              override val end: IntervalDateTime) extends Interval

final case class AvailabilityAgenda(timeInterval: TimeInterval,
                                    preference: AvailabilityAgendaPreference) extends Interval:
  override val start: IntervalDateTime = timeInterval.start
  override val end: IntervalDateTime = timeInterval.end

final case class AvailabilitySchedule(timeInterval: TimeInterval,
                                      preference: SchedulePreference) extends Interval:
  override val start: IntervalDateTime = timeInterval.start
  override val end: IntervalDateTime = timeInterval.end

object TimeInterval:
  def from(start: IntervalDateTime, end: IntervalDateTime): Result[TimeInterval] =
    if (start.isBefore(end)) Right(TimeInterval(start, end))
    else Left(InvalidTimeInterval("start datetime not before end datetime"))