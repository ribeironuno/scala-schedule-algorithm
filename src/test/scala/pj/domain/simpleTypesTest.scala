//package pj.domain
//
//import org.scalatest.funsuite.AnyFunSuiteLike
//import pj.domain.SimpleTypes.*
//
//class simpleTypesTest extends AnyFunSuiteLike:
//
//  test("valid resource id for teacher"):
//    val resourceId = ResourceId.from("T123")
//    assert(resourceId.fold(_ => false, _ => true))
//
//  test("valid resource id for external"):
//    val resourceId = ResourceId.from("E123")
//    assert(resourceId.fold(_ => false, _ => true))
//
//  test("invalid resource id"):
//    val id1 = "TE123"
//    val id2 = ""
//    val id3 = "T1234"
//    val id4 = "T12"
//
//    assert(List(ResourceId.from(id1), ResourceId.from(id2), ResourceId.from(id3), ResourceId.from(id4))
//      .count(x => x.fold(_ => true, _ => false)) == 4)
//
//  test("valid resource name"):
//    val resourceName = ResourceName.from("Teacher 001")
//    assert(resourceName.fold(_ => false, _ => true))
//
//  test("invalid resource name"):
//    val resourceName = ResourceName.from("")
//    assert(!resourceName.fold(_ => false, _ => true))
//
//  test("valid availability preference"):
//    val p1 = AvailabilityPreference.from(1)
//    val p2 = AvailabilityPreference.from(5)
//    assert(List(p1, p2).count(x => x.fold(_ => false, _ => true)) == 2)
//
//  test("invalid availability preference"):
//    val p1 = AvailabilityPreference.from(0)
//    val p2 = AvailabilityPreference.from(6)
//    assert(List(p1, p2).count(x => x.fold(_ => true, _ => false)) == 2)
//
//  test("valid viva title"):
//    val t = VivaTitle.from("Title 1")
//    assert(t.fold(_ => false, _ => true))
//
//  test("invalid viva title"):
//    val t = VivaTitle.from("")
//    assert(!t.fold(_ => false, _ => true))
//
//  test("valid viva student"):
//    val s = VivaStudent.from("Student 001")
//    assert(s.fold(_ => false, _ => true))
//
//  test("invalid viva student"):
//    val s = VivaStudent.from("")
//    assert(!s.fold(_ => false, _ => true))