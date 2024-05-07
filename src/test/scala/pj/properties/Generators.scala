package pj.properties

import org.scalacheck.Gen
import pj.domain.{DomainError, Result}
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, ResourceId, ResourceName, SchedulePreference, VivaDuration, VivaStudent, VivaTitle}

object Generators:

  val RESOURCE_ID_MIN = 1
  val RESOURCE_ID_MAX = 999
  val RESOURCE_NAME_LENGTH_MIN = 3
  val RESOURCE_NAME_LENGTH_MAX = 15
  val AVAILABILITY_AGENDA_PREFERENCE_MIN = 1
  val AVAILABILITY_AGENDA_PREFERENCE_MAX = 5
  val VIVA_TITLE_LENGTH_MIN = 3
  val VIVA_TITLE_LENGTH_MAX = 50
  val VIVA_STUDENT_LENGTH_MIN = 3
  val VIVA_STUDENT_LENGTH_MAX = 15

  /**
   * Converts a Result[T] into a Gen[T]
   *
   * @param result the Result to convert
   */
  private def extractGen[T](result: Result[T]): Gen[T] =
    result.fold(e => Gen.fail, r => Gen.const(r))

  /**
   * Generates a ResourceId
   *
   * @param isTeacher defines if the resource to generate is a teacher or an external
   * @param rids      the list of ResourceIds already generated
   */
  def genResourceId(isTeacher: Boolean, rids: List[ResourceId]): Gen[ResourceId] =
    val prefix = if (isTeacher) "T" else "E"

    val rid = for {
      num <- Gen.chooseNum(RESOURCE_ID_MIN, RESOURCE_ID_MAX)
      rid <- extractGen(ResourceId.from(prefix + "%03d".format(num)))
    } yield rid

    rid.flatMap { id =>
      if (rids.contains(id))
        genResourceId(isTeacher, rids)
      else
        Gen.const(id)
    }

  /**
   * Generates a ResourceName
   *
   */
  def genResourceName: Gen[ResourceName] =
    for {
      charsLen <- Gen.chooseNum(RESOURCE_NAME_LENGTH_MIN, RESOURCE_NAME_LENGTH_MAX)
      chars <- Gen.listOfN(charsLen, Gen.alphaLowerChar)
      rn <- extractGen(ResourceName.from(chars.mkString))
    } yield rn

  /**
   * Generates an IntervalDateTime
   *
   */
  def genIntervalDateTime: Gen[IntervalDateTime] = ???

  /**
   * Generates an AvailabilityAgendaPreference
   *
   */
  def getAvailabilityAgendaPreference: Gen[AvailabilityAgendaPreference] =
    for {
      p <- Gen.chooseNum(AVAILABILITY_AGENDA_PREFERENCE_MIN, AVAILABILITY_AGENDA_PREFERENCE_MAX)
      aap <- extractGen(AvailabilityAgendaPreference.from(DomainError.InvalidPreference.apply)(p.toString))
    } yield aap

  /**
   * Generates a non repeated VivaTitle
   *
   * @param vivaTitles the list of VivaTitles already generated
   */
  def genVivaTitle(vivaTitles: List[VivaTitle]): Gen[VivaTitle] =
    val vt = for {
      charsLen <- Gen.chooseNum(VIVA_TITLE_LENGTH_MIN, VIVA_TITLE_LENGTH_MAX)
      chars <- Gen.listOfN(charsLen, Gen.alphaLowerChar)
      vt <- extractGen(VivaTitle.from(chars.mkString))
    } yield vt

    vt.flatMap { title =>
      if (vivaTitles.contains(title))
        genVivaTitle(vivaTitles)
      else
        Gen.const(title)
    }

  /**
   * Generates a non repeated VivaStudent
   *
   * @param students the list of VivaStudents already generated
   */
  def genVivaStudent(students: List[VivaStudent]): Gen[VivaStudent] =
    val vs = for {
      charsLen <- Gen.chooseNum(VIVA_STUDENT_LENGTH_MIN, VIVA_STUDENT_LENGTH_MAX)
      chars <- Gen.listOfN(charsLen, Gen.alphaLowerChar)
      vs <- extractGen(VivaStudent.from(chars.mkString))
    } yield vs

    vs.flatMap { student =>
      if (students.contains(student))
        genVivaStudent(students)
      else
        Gen.const(student)
    }

  /**
   * Generates a VivaDuration
   *
   */
  def genVivaDuration: Gen[VivaDuration] =
    for {
      h <- Gen.choose(0, 23)
      m <- Gen.choose(0, 59)
      s <- Gen.choose(0, 59)
      vd <- extractGen(VivaDuration.from(f"$h%02d:$m%02d:$s%02d"))
    } yield vd