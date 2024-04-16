//package pj.domain
//
//import org.scalatest.funsuite.AnyFunSuite
//import pj.domain.SimpleTypes.*
//
//import java.time.LocalDateTime
//
//class ResourceTest extends AnyFunSuite:
//  
//  test("teacher with no availabilities"):
//    val resourceId = ResourceId.from("T001")
//    val resourceName = ResourceName.from("Jose Manuel")
//    val t = Teacher.from(resourceId, resourceName, List())
//    assert(!t.fold(_ => false, _ => true))
//  
//  test("teacher with one availability"):
//    val preference = AvailabilityPreference.from(3)
//    val start1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
//    val end1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T09:31:00"))
//    val availability1 = Availability.from(start1, end1, preference)
//    val resourceId = ResourceId.from("T001")
//    val resourceName = ResourceName.from("Jose Manuel")
//    val t = Teacher.from(resourceId, resourceName, List(availability1))
//    assert(t.fold(_ => false, _ => true))
//
//  test("valid teacher with two availabilities where a precedes b"):
//    val preference = AvailabilityPreference.from(3)
//    val start1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
//    val end1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00"))
//    val availability1 = Availability.from(start1, end1, preference)
//
//    val start2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T14:30:00"))
//    val end2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00"))
//    val availability2 = Availability.from(start2, end2, preference)
//
//    val resourceId = ResourceId.from("T001")
//    val resourceName = ResourceName.from("Jose Manuel")
//    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
//    assert(t.fold(_ => false, _ => true))
//
//  test("valid teacher with two availabilities where a meets b"):
//    val preference = AvailabilityPreference.from(3)
//    val start1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
//    val end1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00"))
//    val availability1 = Availability.from(start1, end1, preference)
//
//    val start2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00"))
//    val end2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00"))
//    val availability2 = Availability.from(start2, end2, preference)
//
//    val resourceId = ResourceId.from("T001")
//    val resourceName = ResourceName.from("Jose Manuel")
//    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
//    assert(t.fold(_ => false, _ => true))
//
//  test("invalid teacher with two availabilities overlapping"):
//
//    val preference = AvailabilityPreference.from(3)
//    val start1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
//    val end1 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T12:30:00"))
//    val availability1 = Availability.from(start1, end1, preference)
//
//    val start2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T12:29:00"))
//    val end2 = IntervalDateTime.from(LocalDateTime.parse("2024-05-30T16:30:00"))
//    val availability2 = Availability.from(start2, end2, preference)
//
//    val resourceId = ResourceId.from("T001")
//    val resourceName = ResourceName.from("Jose Manuel")
//    val t = Teacher.from(resourceId, resourceName, List(availability1, availability2))
//    assert(!t.fold(_ => false, _ => true))
