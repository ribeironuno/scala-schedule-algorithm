package pj.properties

import org.scalacheck.Gen
import pj.domain.DomainError.*
import pj.domain.SimpleTypes.*
import pj.domain.{Agenda, AvailabilityAgenda, DomainError, External, Resource, Result, Teacher, TimeInterval, Viva}

import java.time.{LocalDateTime, ZoneOffset}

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
  val AGENDA_VIVAS_MIN = 5
  val AGENDA_VIVAS_MAX = 30

  /**
   * Converts a Result[T] into a Gen[T]
   *
   * @param result the Result to convert
   */
  private def transformResultIntoGen[T](result: Result[T]): Gen[T] =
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
      rid <- transformResultIntoGen(ResourceId.from(prefix + "%03d".format(num)))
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
      rn <- transformResultIntoGen(ResourceName.from(chars.mkString))
    } yield rn

  /**
   * Generates an AvailabilityAgendaPreference
   *
   */
  def getAvailabilityAgendaPreference: Gen[AvailabilityAgendaPreference] =
    for {
      p <- Gen.chooseNum(AVAILABILITY_AGENDA_PREFERENCE_MIN, AVAILABILITY_AGENDA_PREFERENCE_MAX)
      aap <- transformResultIntoGen(AvailabilityAgendaPreference.from(DomainError.InvalidPreference.apply)(p.toString))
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
      vt <- transformResultIntoGen(VivaTitle.from(chars.mkString))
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
      vs <- transformResultIntoGen(VivaStudent.from(chars.mkString))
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
  def genDuration: Gen[VivaDuration] =
    for {
      h <- Gen.choose(0, 23)
      m <- Gen.choose(0, 59)
      s <- if (h == 0 && m == 0) Gen.choose(1, 59) else Gen.choose(0, 59)
      vd <- transformResultIntoGen(VivaDuration.from(f"$h%02d:$m%02d:$s%02d"))
    } yield vd

  /**
   * Generates a VivaDuration with ceiling
   *
   * @param ceiling the ceiling VivaDuration
   */
  def genDurationWithCeiling(ceiling: VivaDuration): Gen[VivaDuration] =
    for {
      possibleDurationInSeconds <- Gen.chooseNum(1, ceiling.toSeconds)
      h <- Gen.chooseNum(0, possibleDurationInSeconds / 3600)
      remainingSecondsAfterHours = possibleDurationInSeconds - (h * 3600)
      m <- Gen.chooseNum(0, remainingSecondsAfterHours / 60)
      remainingSecondsAfterMinutes = remainingSecondsAfterHours - (m * 60)
      s <- Gen.chooseNum(0, remainingSecondsAfterMinutes % 60)
      vd <- transformResultIntoGen(VivaDuration.from(f"$h%02d:$m%02d:$s%02d"))
    } yield vd

  /**
   * Generates a TimeInterval of a random valid start date that has the duration passed
   *
   * @param duration the duration of the interval
   */
  def genGlobalIntervalTime(duration: VivaDuration): Gen[TimeInterval] =
    for {
      start <- Gen.choose(LocalDateTime.MIN.toEpochSecond(ZoneOffset.UTC),
        LocalDateTime.MAX.toEpochSecond(ZoneOffset.UTC) - duration.toSeconds)
      end <- Gen.choose(start + duration.toSeconds, LocalDateTime.MAX.toEpochSecond(ZoneOffset.UTC))

      idtStart <- transformResultIntoGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start))
      idtEnd <- transformResultIntoGen(IntervalDateTime.from(InvalidTimeInterval.apply)(end))

      interval <- transformResultIntoGen(TimeInterval.from(idtStart, idtEnd))
    } yield interval

  /**
   * Given a period of time and a duration, generates a random period of time within it
   *
   * @param globalTimeInterval the global interval
   * @param vivaDuration       the duration of the viva
   */
  def genVivaIntervalTimeOf(globalTimeInterval: TimeInterval, vivaDuration: VivaDuration): Gen[TimeInterval] =
    for {
      start <- Gen.chooseNum(globalTimeInterval.start.toSeconds, globalTimeInterval.end.toSeconds - vivaDuration.toSeconds)

      idtStart <- transformResultIntoGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start))
      idtEnd <- transformResultIntoGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start + vivaDuration.toSeconds))

      interval <- transformResultIntoGen(TimeInterval.from(idtStart, idtEnd))
    } yield interval

  /**
   * Given a list of TimeIntervals generates a list of AvailabilityAgenda
   *
   * @param intervalList time intervals to consider
   */
  def genAvailabilities(intervalList: List[TimeInterval]): Gen[List[AvailabilityAgenda]] =
    for {
      pref <- Gen.listOfN(intervalList.length, getAvailabilityAgendaPreference)
      res <- pref.zip(intervalList).map(r => AvailabilityAgenda(r._2, r._1))
    } yield res

  /**
   * Given a list of TimeInterval, generates a External containing that intervals as availabilities
   *
   * @param intervalList intervals to convert into availabilities
   * @param rids         the list of ResourceIds already generated
   */
  def genExternal(intervalList: List[TimeInterval], rids: List[ResourceId]): Gen[External] =
    for {
      id <- genResourceId(false, rids)
      name <- genResourceName
      availabilities <- genAvailabilities(intervalList)

      external <- transformResultIntoGen(External.from(id, name, availabilities))
    } yield external

  /**
   * Given a list of TimeInterval, generates a Teacher containing that intervals as availabilities
   *
   * @param intervalList intervals to convert into availabilities
   * @param rids         the list of ResourceIds already generated
   */
  def genTeacher(intervalList: List[TimeInterval], rids: List[ResourceId]): Gen[Teacher] =
    for {
      id <- genResourceId(true, rids)
      name <- genResourceName
      availabilities <- genAvailabilities(intervalList)

      teacher <- transformResultIntoGen(Teacher.from(id, name, availabilities))
    } yield teacher

  def genVivas(vivaIntervals: List[TimeInterval]): Gen[List[Viva]] = ???

  def genAgenda(): Gen[Agenda] =
    for {
      numOfVivas <- Gen.chooseNum(AGENDA_VIVAS_MIN, AGENDA_VIVAS_MAX)
      globalDuration <- genDuration
      globalTimeInterval <- genGlobalIntervalTime(globalDuration)
      vivaDuration <- genDurationWithCeiling(globalDuration)
      vivaIntervals <- Gen.listOfN(numOfVivas, genVivaIntervalTimeOf(globalTimeInterval, vivaDuration))
      vivas <- genVivas(vivaIntervals)
      agenda <- transformResultIntoGen(Agenda.from(vivaDuration, vivas))
    } yield agenda