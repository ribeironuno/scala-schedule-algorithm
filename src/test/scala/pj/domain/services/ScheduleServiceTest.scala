package pj.domain.services

import org.scalatest.funsuite.AnyFunSuiteLike
import pj.domain.DomainError.{InvalidAvailabilityAgendaPreference, InvalidResourceId, InvalidTimeInterval}
import pj.domain.SimpleTypes.*
import pj.domain.{AvailabilityAgenda, DomainError, Interval, TimeInterval}

class ScheduleServiceTest extends AnyFunSuiteLike:

  test("rebuildAvailabilitiesMap is correct - before and after - alter first interval"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa5 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T11:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4, aa5) match
      case (Right(rid), Right(a1), Right(a2), Right(a3), Right(a4), Right(a5)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid -> List(a1, a2))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid -> List(a4, a5, a2)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")


  test("rebuildAvailabilitiesMap is correct - before and after - alter second interval"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T15:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T15:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa5 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4, aa5) match
      case (Right(rid), Right(a1), Right(a2), Right(a3), Right(a4), Right(a5)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid -> List(a1, a2))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid -> List(a1, a4, a5)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")


  test("rebuildAvailabilitiesMap is correct - before - alter first interval"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T10:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4) match
      case (Right(rid), Right(a1), Right(a2), Right(a3), Right(a4)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid -> List(a1, a2))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid -> List(a4, a2)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")

  test("rebuildAvailabilitiesMap is correct - before - alter second interval"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T15:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T15:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4) match
      case (Right(rid), Right(a1), Right(a2), Right(a3), Right(a4)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid -> List(a1, a2))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid -> List(a1, a4)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")

  test("rebuildAvailabilitiesMap is correct - after - alter second interval"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4) match
      case (Right(rid), Right(a1), Right(a2), Right(a3), Right(a4)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid -> List(a1, a2))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid -> List(a1, a4)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")

  test("rebuildAvailabilitiesMap is correct - before - more than one resource"):

    val rid1 = for {
      rid <- ResourceId.from("T001")
    } yield rid

    val aa1 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa2 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa3 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa4 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val rid2 = for {
      rid <- ResourceId.from("T002")
    } yield rid

    val aa5 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T09:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T12:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa6 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa7 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T17:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    val aa8 = for {
      idt1 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T14:00:00")
      idt2 <- IntervalDateTime.from(InvalidTimeInterval.apply)("2024-05-20T16:00:00")
      ti1 <- TimeInterval.from(idt1, idt2)
      aap1 <- AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    } yield AvailabilityAgenda(ti1, aap1)

    (rid1, aa1, aa2, aa3, aa4, rid2, aa5, aa6, aa7, aa8) match
      case (Right(rid1), Right(a1), Right(a2), Right(a3), Right(a4), Right(rid2), Right(a5), Right(a6), Right(a7), Right(a8)) =>

        val map: Map[ResourceId, List[AvailabilityAgenda]] = Map(rid1 -> List(a1, a2), rid2 -> List(a5, a6))
        val updatedMap = ScheduleService.rebuildAvailabilitiesMap(a3, map)
        assert(updatedMap == Map[ResourceId, List[AvailabilityAgenda]](rid1 -> List(a1, a4), rid2 -> List(a1, a8)))

      case _ =>
        Left("Error creating AvailabilityAgenda instances")