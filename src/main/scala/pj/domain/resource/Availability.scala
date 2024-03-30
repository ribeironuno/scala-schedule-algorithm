package pj.domain.resource

import pj.domain.DomainError.InvalidAvailability
import pj.domain.Result
import pj.domain.simpleTypes.SimpleTypes.*

final case class Availability private(start: AvailabilityDateTime, end: AvailabilityDateTime, preference: AvailabilityPreference)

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

  extension (a: Availability)
    def precedes(b: Availability): Boolean = a.end.isBefore(b.start)
    def meets(b: Availability): Boolean = a.end.isEqual(b.start)
    def overlaps(b: Availability): Boolean = a.start.isBefore(b.start) && a.end.isBefore(b.start)
    def finishedBy(b: Availability): Boolean = a.start.isBefore(b.start) && a.end.isEqual(b.end)
    def contains(b: Availability): Boolean = a.start.isBefore(b.start) && a.end.isAfter(b.end)
    def starts(b: Availability): Boolean = a.start.isEqual(b.start) && a.end.isBefore(b.end)
    def equals(b: Availability): Boolean = a.start.isEqual(b.start) && a.end.isEqual(b.end)
    //converse
    def startedBy(b: Availability): Boolean = b.starts(a)
    def during(b: Availability): Boolean = b.contains(a)
    def finishes(b: Availability): Boolean = b.finishedBy(a)
    def overlappedBy(b: Availability): Boolean = b.overlaps(a)
    def metBy(b: Availability): Boolean = b.meets(a)
    def precededBy(b: Availability): Boolean = b.precedes(a)