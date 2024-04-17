/*
package pj.domain

import org.scalatest.funsuite.AnyFunSuite
import pj.domain.SimpleTypes.IntervalDateTime
import pj.domain.services.IntervalService

class FindIntersectionsTest extends AnyFunSuite:
  test("asklkaskld"):
    val listA = List[Interval]()
    val listB = List[Interval]()

    val a = for {
      i1 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T08:00:00")
      i2 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T12:00:00")
      ta <- TimeInterval.from(i1, i2)
      i3 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T12:00:00")
      i4 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T14:00:00")
      tb <- TimeInterval.from(i3, i4)
      i5 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T16:00:00")
      i6 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T17:00:00")
      tc <- TimeInterval.from(i5, i6)
    } yield ta +: tb +: tc +: listA

    val b = for {
      i1 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T07:45:00")
      i2 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T11:00:00")
      ta <- TimeInterval.from(i1, i2)
      i3 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T12:00:00")
      i4 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T14:00:00")
      tb <- TimeInterval.from(i3, i4)
      i5 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T16:00:00")
      i6 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T16:30:00")
      tc <- TimeInterval.from(i5, i6)
      i7 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T18:00:00")
      i8 <- IntervalDateTime.from(DomainError.InvalidTimeInterval.apply)("2024-05-30T19:30:00")
      td <- TimeInterval.from(i7, i8)
    } yield ta +: tb +: tc +: td +: listA

    for {
      listA <- a
      listB <- b
    } yield {
      println(listA)
      println(listB)
      print(IntervalService.findIntersections(listA, listB, 30))
    }*/
