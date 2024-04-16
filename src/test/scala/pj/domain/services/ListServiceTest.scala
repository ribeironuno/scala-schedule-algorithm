package pj.domain.services

import org.scalatest.funsuite.AnyFunSuiteLike
import pj.domain.DomainError.InvalidVivaJuryConstitution
import pj.domain.SimpleTypes.*
import pj.domain.services.IntervalService.hasIntersectionsConflicts
import pj.domain.{DomainError, TimeInterval}

class ListServiceTest extends AnyFunSuiteLike:

  test("hasIntersectionsConflicts is correct for TimeInterval 1"):
    val result = for {

      idt1 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T09:30:00")
      idt2 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:30:00")

      idt3 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T12:30:00")
      idt4 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:30:00")

      idt5 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:31:00")
      idt6 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T16:30:00")

      i1 <- TimeInterval.from(idt1, idt2)
      i2 <- TimeInterval.from(idt3, idt4)
      i3 <- TimeInterval.from(idt5, idt6)

    } yield List(i3, i1, i2)

    result match
      case Left(_) => assert(false)
      case Right(l) => assert(!hasIntersectionsConflicts(l))

  test("hasIntersectionsConflicts is incorrect for TimeInterval 1"):
    val result = for {

      idt1 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T09:30:00")
      idt2 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T13:30:00")

      idt3 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T12:30:00")
      idt4 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:30:00")

      idt5 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:31:00")
      idt6 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T16:30:00")

      i1 <- TimeInterval.from(idt1, idt2)
      i2 <- TimeInterval.from(idt3, idt4)
      i3 <- TimeInterval.from(idt5, idt6)

    } yield List(i3, i1, i2)

    result match
      case Left(_) => assert(false)
      case Right(l) => assert(hasIntersectionsConflicts(l))




