package pj.domain

import org.scalatest.funsuite.AnyFunSuiteLike
import pj.domain.DomainError.*
import pj.domain.SimpleTypes.*
import pj.domain.services.IntervalService
import java.time.LocalDateTime
import scala.collection.immutable.HashMap

class IntervalServiceTest extends AnyFunSuiteLike:

  
  test("return an empty HashMap when input HashMap is empty"):
    val hm = HashMap.empty[ResourceId, List[TimeInterval]]
    val aa = for {
      t1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      t2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(t1, t2)
      ap <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, ap)

    aa match
      case Right(agenda) => assert(IntervalService.removeAvailabilitiesFromResources(agenda, hm) == HashMap.empty)
      case Left(_) => fail("Failed to create AvailabilityAgenda")


  test("return the same HashMap when AvailabilitySchedule does not overlap with any TimeInterval in the HashMap"):
    val hm = HashMap("resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00").right.get).right.get))
    val aa = for {
      t1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      t2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      ti1 <- TimeInterval.from(t1, t2)
      ap <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, ap)

    aa match
      case Right(agenda) => assert(IntervalService.removeAvailabilitiesFromResources(agenda, hm) == hm)
      case Left(_) => fail("Failed to create AvailabilityAgenda")

  test("remove the overlapping TimeInterval from the HashMap"):
    val hm = HashMap("resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00").right.get).right.get))
    val aa = for {
      t1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      t2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(t1, t2)
      ap <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, ap)

    aa match
      case Right(agenda) => assert(IntervalService.removeAvailabilitiesFromResources(agenda, hm) == HashMap.empty)
      case Left(_) => fail("Failed to create AvailabilityAgenda")

  test("split the overlapping TimeInterval into two TimeIntervals in the HashMap"):
    val hm = HashMap("resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00").right.get).right.get))
    val aa = for {
      t1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00")
      t2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T13:00:00")
      ti1 <- TimeInterval.from(t1, t2)
      ap <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, ap)

    aa match
      case Right(agenda) =>
        val expected = HashMap("resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00").right.get).right.get, TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T13:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00").right.get).right.get))
        assert(IntervalService.removeAvailabilitiesFromResources(agenda, hm) == expected)
      case Left(_) => fail("Failed to create AvailabilityAgenda")

  test("handle multiple ResourceIds in the HashMap"):
    val hm = HashMap(
      "resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00").right.get).right.get),
      "resource2" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T18:00:00").right.get).right.get)
    )
    val aa = for {
      t1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00")
      t2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T13:00:00")
      ti1 <- TimeInterval.from(t1, t2)
      ap <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, ap)

    aa match
      case Right(agenda) =>
        val expected = HashMap(
          "resource1" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00").right.get).right.get, TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T13:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00").right.get).right.get),
          "resource2" -> List(TimeInterval.from(IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00").right.get, IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T18:00:00").right.get).right.get)
        )
        assert(IntervalService.removeAvailabilitiesFromResources(agenda, hm) == expected)
      case Left(_) => fail("Failed to create AvailabilityAgenda")