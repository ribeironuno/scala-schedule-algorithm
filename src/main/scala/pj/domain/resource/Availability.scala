package pj.domain.resource

import pj.domain.DomainError.InvalidAvailability
import pj.domain.simpleTypes.SimpleTypes.*
import pj.domain.Result

final case class Availability(start: AvailabilityDateTime, end: AvailabilityDateTime)

object Availability:
  private val errorMessage = "start datetime not before end datetime"

  def from(start: AvailabilityDateTime, end: AvailabilityDateTime): Result[Availability] =
    if(end.isBefore(start) || end.isEqual(start)) Right(Availability(start, end)) else Left(InvalidAvailability(errorMessage))