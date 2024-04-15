//package pj.domain
//
//import org.scalatest.funsuite.AnyFunSuiteLike
//import pj.domain.SimpleTypes.*
//
//import java.time.LocalDateTime
//
//class VivaJuryTest extends AnyFunSuiteLike:
//
//  private val preference = AvailabilityPreference.from(3)
//  private val start = IntervalDateTime.from(LocalDateTime.parse("2024-01-01T00:00:00"))
//  private val end = IntervalDateTime.from(LocalDateTime.parse("2024-01-02T00:00:00"))
//  private val availability = Availability.from(start, end, preference)
//  private val availabilities = List(availability)
//
//  test("Viva jury is correct with 1 of each and 2 coAdvisors"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val coAdvisorE = External.from(ResourceId.from("E001"), ResourceName.from("Name"), availabilities)
//    val coAdvisorT = Teacher.from(ResourceId.from("T003"), ResourceName.from("Name"), availabilities)
//    val coAdvisorList: List[Result[Resource]] = List(coAdvisorE, coAdvisorT)
//
//    val superAdvisor = External.from(ResourceId.from("E002"), ResourceName.from("Name"), availabilities)
//
//    val vivaJury = VivaJury.from(president, advisor, coAdvisorList, List(superAdvisor))
//    assert(vivaJury.fold(_ => false, _ => true))
//
//  test("Viva jury is correct with empty lists"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val vivaJury = VivaJury.from(president, advisor, List(), List())
//    assert(vivaJury.fold(_ => false, _ => true))
//
//  test("Viva jury is correct with 6 on each list of each type"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val coAdvisorE1 = External.from(ResourceId.from("E001"), ResourceName.from("Name"), availabilities)
//    val coAdvisorE2 = External.from(ResourceId.from("E002"), ResourceName.from("Name"), availabilities)
//    val coAdvisorE3 = External.from(ResourceId.from("E003"), ResourceName.from("Name"), availabilities)
//    val coAdvisorT1 = Teacher.from(ResourceId.from("T004"), ResourceName.from("Name"), availabilities)
//    val coAdvisorT2 = Teacher.from(ResourceId.from("T005"), ResourceName.from("Name"), availabilities)
//    val coAdvisorT3 = Teacher.from(ResourceId.from("T006"), ResourceName.from("Name"), availabilities)
//    val coAdvisorList: List[Result[Resource]] = List(coAdvisorE1, coAdvisorE2, coAdvisorE3, coAdvisorT1, coAdvisorT2, coAdvisorT3)
//
//    val superAdvisor1 = External.from(ResourceId.from("E004"), ResourceName.from("Name"), availabilities)
//    val superAdvisor2 = External.from(ResourceId.from("E005"), ResourceName.from("Name"), availabilities)
//    val superAdvisor3 = External.from(ResourceId.from("E006"), ResourceName.from("Name"), availabilities)
//    val superAdvisor4 = External.from(ResourceId.from("E007"), ResourceName.from("Name"), availabilities)
//    val superAdvisor5 = External.from(ResourceId.from("E008"), ResourceName.from("Name"), availabilities)
//    val superAdvisor6 = External.from(ResourceId.from("E009"), ResourceName.from("Name"), availabilities)
//    val superAdvisorList = List(superAdvisor1, superAdvisor2, superAdvisor3, superAdvisor4, superAdvisor5, superAdvisor6)
//
//
//    val vivaJury = VivaJury.from(president, advisor, coAdvisorList, superAdvisorList)
//    assert(vivaJury.fold(_ => false, _ => true))
//
//
//  test("Viva jury is incorrect with president and advisor being equals, and emppty list"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val vivaJury = VivaJury.from(president, president, List(), List())
//    assert(vivaJury.fold(_ => true, _ => false))
//
//  test("Viva jury is incorrect coAdvisors repeated"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val coAdvisorE1 = External.from(ResourceId.from("E001"), ResourceName.from("Name"), availabilities)
//    val coAdvisorT1 = Teacher.from(ResourceId.from("T004"), ResourceName.from("Name"), availabilities)
//    val coAdvisorList: List[Result[Resource]] = List(coAdvisorE1, coAdvisorE1, coAdvisorE1, coAdvisorT1, coAdvisorT1, coAdvisorT1)
//
//    val vivaJury = VivaJury.from(president, advisor, coAdvisorList, List())
//    assert(vivaJury.fold(_ => true, _ => false))
//
//  test("Viva jury is incorrect supervisors repeated"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val superAdvisor1 = External.from(ResourceId.from("E004"), ResourceName.from("Name"), availabilities)
//    val superAdvisor6 = External.from(ResourceId.from("E009"), ResourceName.from("Name"), availabilities)
//    val superAdvisorList = List(superAdvisor1, superAdvisor1, superAdvisor6, superAdvisor6, superAdvisor6, superAdvisor6)
//
//    val vivaJury = VivaJury.from(president, advisor, List(), superAdvisorList)
//    assert(vivaJury.fold(_ => true, _ => false))
//
//  test("Viva jury is incorrect with coAdvisors and superAdvisors sharing same resource"):
//    val president = Teacher.from(ResourceId.from("T001"), ResourceName.from("Name"), availabilities)
//
//    val advisor = Teacher.from(ResourceId.from("T002"), ResourceName.from("Name"), availabilities)
//
//    val external1 = External.from(ResourceId.from("E001"), ResourceName.from("Name"), availabilities)
//    val external2 = External.from(ResourceId.from("E002"), ResourceName.from("Name"), availabilities)
//    val external3 = External.from(ResourceId.from("E003"), ResourceName.from("Name"), availabilities)
//
//    val coAdvisorList: List[Result[Resource]] = List(external1)
//    val superAdvisorList = List(external2, external3, external1)
//
//    val vivaJury = VivaJury.from(president, advisor, coAdvisorList, superAdvisorList)
//    assert(vivaJury.fold(_ => true, _ => false))
//
//
