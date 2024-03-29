package pj.resource

import org.scalatest.funsuite.AnyFunSuite
import pj.domain.resource.{Availability, Teacher}
import pj.domain.simpleTypes.SimpleTypes.*

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ResourceTest extends AnyFunSuite:

  val formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

  test("teacher with one availability"):
    val preference = AvailabilityPreference.from(3)
    val start1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00", formatter))
    val end1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:31:00", formatter))
    val availability1 = Availability.from(start1, end1, preference)
    val resourceId = ResourceId.from("T001")
    val resourceName = ResourceName.from("Jose Manuel")
    val t = Teacher.from(resourceId, resourceName, List(availability1))
    assert(t.fold(_ => false, _ => true))

  test("valid teacher with two availabilities where a precedes b"):
    val preference = AvailabilityPreference.from(3)
    val start1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00", formatter))
    val end1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00", formatter))
    val availability1 = Availability.from(start1, end1, preference)

    val start2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T14:30:00", formatter))
    val end2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00", formatter))
    val availability2 = Availability.from(start2, end2, preference)

    val resourceId = ResourceId.from("T001")
    val resourceName = ResourceName.from("Jose Manuel")
    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
    assert(t.fold(_ => false, _ => true))

  test("valid teacher with two availabilities where a meets b"):
    val preference = AvailabilityPreference.from(3)
    val start1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00", formatter))
    val end1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00", formatter))
    val availability1 = Availability.from(start1, end1, preference)

    val start2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00", formatter))
    val end2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00", formatter))
    val availability2 = Availability.from(start2, end2, preference)

    val resourceId = ResourceId.from("T001")
    val resourceName = ResourceName.from("Jose Manuel")
    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
    assert(t.fold(_ => false, _ => true))

  test("invalid teacher with two availabilities overlapping"):

    val preference = AvailabilityPreference.from(3)
    val start1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00", formatter))
    val end1 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00", formatter))
    val availability1 = Availability.from(start1, end1, preference)

    val start2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T12:29:00", formatter))
    val end2 = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00", formatter))
    val availability2 = Availability.from(start2, end2, preference)

    val resourceId = ResourceId.from("T001")
    val resourceName = ResourceName.from("Jose Manuel")
    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
    assert(!t.fold(_ => false, _ => true))
