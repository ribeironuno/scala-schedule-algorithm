package pj.domain.resource

import pj.domain.DomainError.InvalidAvailability
import pj.domain.simpleTypes.SimpleTypes.*
import pj.domain.Result

final case class Availability(start: AvailabilityDateTime, end: AvailabilityDateTime, preference: AvailabilityPreference)

object Availability:
  def from(start: Result[AvailabilityDateTime], end: Result[AvailabilityDateTime], preference: Result[AvailabilityPreference]): Result[Availability] =
    for {
      start <- start
      end <- end
      preference <- preference
      availability <-
        if (start.isBefore(end)) Right(Availability(start, end, preference))
        else Left(InvalidAvailability("start datetime not before end datetime"))
    } yield availability