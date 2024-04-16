package pj.domain

import org.scalatest.funsuite.AnyFunSuiteLike
import pj.domain.DomainError.*
import pj.domain.SimpleTypes.*

class SimpleTypesTest extends AnyFunSuiteLike:

  test("valid resource id for teacher"):
    val resourceId = ResourceId.from("T123")
    assert(resourceId.fold(_ => false, _ => true))


  test("valid resource id for external"):
    val resourceId = ResourceId.from("E123")
    assert(resourceId.fold(_ => false, _ => true))


  test("invalid resource id"):
    val id1 = "TE123"
    val id2 = ""
    val id3 = "T1234"
    val id4 = "T12"

    assert(List(ResourceId.from(id1), ResourceId.from(id2), ResourceId.from(id3), ResourceId.from(id4))
      .count(x => x.fold(_ => true, _ => false)) == 4)


  test("valid resource name"):
    val resourceName = ResourceName.from("Teacher 001")
    assert(resourceName.fold(_ => false, _ => true))


  test("invalid resource name"):
    val resourceName = ResourceName.from("")
    assert(!resourceName.fold(_ => false, _ => true))


  test("valid availability preference"):
    val p1 = AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("1")
    val p2 = AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("5")
    assert(List(p1, p2).count(x => x.fold(_ => false, _ => true)) == 2)


  test("invalid availability preference"):
    val p1 = AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("0")
    val p2 = AvailabilityAgendaPreference.from(InvalidAvailabilityAgendaPreference.apply)("6")
    assert(List(p1, p2).count(x => x.fold(_ => true, _ => false)) == 2)


  test("valid viva title"):
    val t = VivaTitle.from("Title 1")
    assert(t.fold(_ => false, _ => true))


  test("invalid viva title"):
    val t = VivaTitle.from("")
    assert(!t.fold(_ => false, _ => true))


  test("valid viva student"):
    val s = VivaStudent.from("Student 001")
    assert(s.fold(_ => false, _ => true))


  test("invalid viva student"):
    val s = VivaStudent.from("")
    assert(!s.fold(_ => false, _ => true))


  test("valid IntervalDateTime from string"):
    val dateTimeStr = "2022-01-01T10:00:00"
    val intervalDateTime = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr)
    assert(intervalDateTime.fold(_ => false, _ => true))


  test("invalid IntervalDateTime from string"):
    val dateTimeStr = "invalid-date-time"
    val intervalDateTime = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr)
    assert(!intervalDateTime.fold(_ => false, _ => true))


  test("IntervalDateTime isBefore"):
    val dateTimeStr1 = "2022-01-01T10:00:00"
    val dateTimeStr2 = "2022-01-01T11:00:00"
    val intervalDateTime1 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr1)
    val intervalDateTime2 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr2)
    for {
      idt1 <- intervalDateTime1
      idt2 <- intervalDateTime2
    } yield assert(idt1.isBefore(idt2))


  test("IntervalDateTime isEqual"):
    val dateTimeStr = "2022-01-01T10:00:00"
    val intervalDateTime1 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr)
    val intervalDateTime2 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr)
    for {
      idt1 <- intervalDateTime1
      idt2 <- intervalDateTime2
    } yield assert(idt1.isEqual(idt2))


  test("IntervalDateTime isAfter"):
    val dateTimeStr1 = "2022-01-01T11:00:00"
    val dateTimeStr2 = "2022-01-01T10:00:00"
    val intervalDateTime1 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr1)
    val intervalDateTime2 = IntervalDateTime.from(InvalidTimeInterval.apply)(dateTimeStr2)
    for {
      idt1 <- intervalDateTime1
      idt2 <- intervalDateTime2
    } yield assert(idt1.isAfter(idt2))