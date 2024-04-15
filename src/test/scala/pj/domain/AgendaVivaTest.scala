//package pj.domain
//
//import org.scalatest.funsuite.AnyFunSuiteLike
//import pj.domain.DomainError.{InvalidVivaJuryConstitution, InvalidVivaStudent, InvalidVivaTitle}
//import pj.domain.SimpleTypes.{IntervalDateTime, AvailabilityAgendaPreference, ResourceId, ResourceName, VivaStudent, VivaTitle}
//
//import java.time.LocalDateTime
//
//class AgendaVivaTest extends AnyFunSuiteLike:
//
//  private val preference = AvailabilityPreference.from(3)
//  private val start = IntervalDateTime.from(LocalDateTime.parse("2024-01-01T00:00:00"))
//  private val end = IntervalDateTime.from(LocalDateTime.parse("2024-01-02T00:00:00"))
//  private val availability = Availability.from(start, end, preference)
//  private val availabilities = List(availability)
//
//  private val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//  private val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//  private val validVivaJury = VivaJury.from(president, advisor, List(), List())
//
//
//  test("Viva is correct 1"):
//    val title = VivaTitle.from("Title 1")
//    val student = VivaStudent.from("Student")
//
//    val viva = Viva.from(title, student, validVivaJury)
//    assert(viva.fold(_ => false, _ => true))
//
//  test("Viva is incorrect with title error"):
//    val title = Left(InvalidVivaTitle("malformed"))
//    val student = VivaStudent.from("Student")
//
//    val viva = Viva.from(title, student, validVivaJury)
//    assert(viva.fold(_ => true, _ => false))
//
//  test("Viva is incorrect with student error"):
//    val title = VivaTitle.from("Title 1")
//    val student = Left(InvalidVivaStudent("malformed"))
//
//    val viva = Viva.from(title, student, validVivaJury)
//    assert(viva.fold(_ => true, _ => false))
//
//  test("Viva is incorrect with jury error"):
//    val title = VivaTitle.from("Title 1")
//    val student = VivaStudent.from("Student")
//
//    val viva = Viva.from(title, student, Left(InvalidVivaJuryConstitution("malformed")))
//    assert(viva.fold(_ => true, _ => false))
//
//  test("Viva is incorrect with errors on everything"):
//    val viva = Viva.from(Left(InvalidVivaTitle("malformed")), Left(InvalidVivaStudent("malformed")), Left(InvalidVivaJuryConstitution("malformed")))
//    assert(viva.fold(_ => true, _ => false))
//
