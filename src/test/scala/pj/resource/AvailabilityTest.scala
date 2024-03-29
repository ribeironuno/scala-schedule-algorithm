package pj.resource

import org.scalatest.funsuite.AnyFunSuite
import pj.domain.resource.Availability
import pj.domain.simpleTypes.SimpleTypes.*

import java.time.LocalDateTime

class AvailabilityTest extends AnyFunSuite:

  test("availability with equal start and end datetime"):
    val preference = AvailabilityPreference.from(3)
    val start = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
    val end = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
    val a = Availability.from(start, end, preference)
    assert(!a.fold(_ => false, _ => true))

  test("availability with end datetime before start"):
    val preference = AvailabilityPreference.from(3)
    val start = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
    val end = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:29:00"))
    val a = Availability.from(start, end, preference)
    assert(!a.fold(_ => false, _ => true))

  test("valid availability"):
    val preference = AvailabilityPreference.from(3)
    val start = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:30:00"))
    val end = AvailabilityDateTime.from(LocalDateTime.parse("2024-05-30T09:31:00"))
    val a = Availability.from(start, end, preference)
    assert(a.fold(_ => false, _ => true))

