package pj.domain.services

import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.shouldBe
import pj.domain.DomainError.InvalidVivaJuryConstitution
import pj.domain.SimpleTypes.*
import pj.domain.services.IntervalService.hasIntersectionsConflicts
import pj.domain.{DomainError, Interval, TimeInterval}

class ListServiceTest extends AnyFunSuiteLike:

  // Tests for ordered

  test("ordered is correct for TimeInterval 1 - spaced times"):
    val assertionResult = for {

      idt1 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T09:30:00")
      idt2 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:00:00")

      idt3 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T12:00:00")
      idt4 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:00:00")

      idt5 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T16:00:00")
      idt6 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T17:00:00")

      ti1 <- TimeInterval.from(idt1, idt2)
      ti2 <- TimeInterval.from(idt3, idt4)
      ti3 <- TimeInterval.from(idt5, idt6)

      l <- Right(List(ti1, ti3, ti2))

      ordered <- Right(ListService.orderList(l))

      assertion <- Right(ordered shouldBe List(ti1, ti2, ti3))

    } yield assertion

    assertionResult match
      case Left(_) => assert(false)
      case Right(a) => a

  test("ordered is correct for TimeInterval 2 - short times"):
    val result = for {

      idt1 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T09:30:00")
      idt2 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:00:00")

      idt3 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:00:01")
      idt4 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:00:00")

      idt5 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:00:01")
      idt6 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T17:00:00")

      ti1 <- TimeInterval.from(idt1, idt2)
      ti2 <- TimeInterval.from(idt3, idt4)
      ti3 <- TimeInterval.from(idt5, idt6)

      l <- Right(List(ti3, ti1, ti2))

      ordered <- Right(ListService.orderList(l))

      isCorrect <- Right(ordered shouldBe List(ti1, ti2, ti3))

    } yield isCorrect

    result match
      case Left(_) => assert(false)
      case Right(a) => a

  test("ordered is incorrect for TimeInterval 1"):
    val result = for {

      idt1 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T09:30:00")
      idt2 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:00:00")

      idt3 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T10:00:01")
      idt4 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:00:00")

      idt5 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T15:00:01")
      idt6 <- IntervalDateTime.from(InvalidVivaJuryConstitution.apply)("2024-05-30T17:00:00")

      ti1 <- TimeInterval.from(idt1, idt2)
      ti2 <- TimeInterval.from(idt3, idt4)
      ti3 <- TimeInterval.from(idt5, idt6)

      l <- Right(List(ti3, ti1, ti2))

      ordered <- Right(ListService.orderList(l))

      isCorrect <- Right(ordered shouldBe List(ti3, ti1, ti2ch))
    } yield isCorrect

    result match
      case Left(_) => assert(false)
      case Right(a) => a

