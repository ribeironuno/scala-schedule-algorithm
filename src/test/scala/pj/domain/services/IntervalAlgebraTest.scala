//package pj.domain
//
//import org.scalatest.funsuite.AnyFunSuiteLike
//import pj.domain
//import pj.domain.DomainError.InvalidAvailability
//import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime}
//import pj.domain.Result
//
//import java.time.LocalDateTime
//import java.time.format.DateTimeFormatter
//
//class AvailabilityIntervalAlgebraTest extends AnyFunSuiteLike:
//
//  private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
//  private val pref = AvailabilityAgendaPreference.from(InvalidAvailability.apply)()
//
//  test("Precedes is correct 1"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T00:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-07T00:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-10T00:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(a.precedes(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Precedes is correct 2"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T11:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-01T15:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-01T15:00:01", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-01T17:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(a.precedes(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Precedes is incorrect 1"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T00:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-10T00:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(!a.precedes(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Precedes is incorrect 2"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T11:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-01T15:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-01T15:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-01T17:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(!a.precedes(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Meets is correct 1"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T00:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-10T00:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(a.meets(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Meets is correct 2"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T11:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-01T12:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-01T12:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-01T13:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(a.meets(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Meets is incorrect 1"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T00:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-05T00:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-06T00:00:00", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-10T00:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(!a.meets(b))
//      case _ => fail("Failed to obtain valid availability")
//
//  test("Meets is incorrect 2"):
//    val ldtA1 = LocalDateTime.parse("2024-01-01T10:00:00", formatter)
//    val ldtA2 = LocalDateTime.parse("2024-01-01T12:00:00", formatter)
//    val a: Result[Availability] = Availability.from(IntervalDateTime.from(ldtA1), IntervalDateTime.from(ldtA2), pref)
//
//    val ldtB1 = LocalDateTime.parse("2024-01-01T12:00:01", formatter)
//    val ldtB2 = LocalDateTime.parse("2024-01-01T13:00:00", formatter)
//    val b: Result[Availability] = Availability.from(IntervalDateTime.from(ldtB1), IntervalDateTime.from(ldtB2), pref)
//
//    (a, b) match
//      case (Right(a), Right(b)) => assert(!a.meets(b))
//      case _ => fail("Failed to obtain valid availability")
