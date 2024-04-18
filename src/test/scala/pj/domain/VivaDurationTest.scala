package pj.domain

import org.scalatest.funsuite.AnyFunSuiteLike
import pj.domain.DomainError.{InvalidTimeInterval, InvalidVivaDuration}
import pj.domain.SimpleTypes.{IntervalDateTime, VivaDuration}

class VivaDurationTest extends AnyFunSuiteLike:

  test("VivaDuration is correct 1"):
    val vd = VivaDuration.from("01:00:30")
      .fold(e => Left(InvalidVivaDuration("Invalid VivaDuration in tests")), vd => Right(vd))
    vd match
      case Right(vd1) =>
        assert(vd1.toString == "01:00:30")
      case _ => Left("Test VivaDuration is correct 1 failed")


  test("VivaDuration is correct 2"):
    val vd = VivaDuration.from("02:30:30")
      .fold(e => Left(InvalidVivaDuration("Invalid VivaDuration in tests")), vd => Right(vd))
    vd match
      case Right(vd1) =>
        assert(vd1.toString.equals("02:30:30"))
      case _ => Left("Test VivaDuration is correct 2 failed")


  test("VivaDuration is incorrect"):
    val vd = VivaDuration.from("25:00:00")
      .fold(e => Left(InvalidVivaDuration("Invalid VivaDuration in tests")), vd => Right(vd))
    vd match
      case Left(_) => assert(true)
      case _ => assert(false)


  test("VivaDuration fits into interval"):
    for{
      vd <- VivaDuration.from("01:00:00")
      start <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T10:00:00")
      end <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T12:00:00")
    } yield assert(vd.fitsInto(start, end))


  test("VivaDuration does not fit into interval"):
    for {
      vd <- VivaDuration.from("03:00:00")
      start <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T10:00:00")
      end <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T12:00:00")
    } yield assert(!vd.fitsInto(start, end))


  test("VivaDuration fits into interval exactly"):
    for {
      vd <- VivaDuration.from("02:00:00")
      start <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T10:00:00")
      end <- IntervalDateTime.from(InvalidTimeInterval.apply)("2022-01-02T12:00:00")
    } yield assert(vd.fitsInto(start, end))