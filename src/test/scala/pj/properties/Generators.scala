package pj.properties

import org.scalacheck.Gen
import pj.domain.DomainError.*
import pj.domain.SimpleTypes.*
import pj.domain.services.IntervalService.{meets, metBy, precededBy, precedes}
import pj.domain.{Agenda, DomainError, External, Resource, Result, Teacher, TimeInterval, Viva}

import java.time.{LocalDateTime, ZoneOffset}
import scala.annotation.tailrec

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
  val AGENDA_VIVAS_MAX = 30
  val AGENDA_VIVAS_MIN = 5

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
      s <- Gen.choose(0, 59)
      vd <- transformResultIntoGen(VivaDuration.from(f"$h%02d:$m%02d:$s%02d"))
    } yield vd

  def genDurationWithCeiling(ceiling: VivaDuration): Gen[VivaDuration] = ???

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

  //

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


  def genExternal(interval: List[TimeInterval]): Gen[External] = ???

  def genTeacher(interval: List[TimeInterval]): Gen[Teacher] = ???

  def genVivaIntervals(numOfVivas: Int): Gen[List[TimeInterval]] = ???

  /**
   * Finds the eligible resources for a predefined viva interval. This function iterates over the already processed
   * intervals (acc3) and checks if the targetInterval, which is the current interval being processed, intersects
   * with any of the processed intervals. If an intersection is found, it implies that the resources present in that
   * interval are not eligible, as one resource cannot be in two places at the same time.
   *
   * @param targetInterval     the predefined viva interval
   * @param availableResources the list of available resources
   * @param processedIntervals accumulator from the parent function that refers to the intervals that were already processed
   * @return list of the eligible resources
   */
  def findEligibleResources(targetInterval: TimeInterval, availableResources: List[String],
                            processedIntervals: List[(TimeInterval, List[String])]): List[String] =

    val result = processedIntervals.foldLeft(List[String](), availableResources)((acc, e) => {
      if (precedes(targetInterval, e._1) || meets(targetInterval, e._1) || metBy(targetInterval, e._1) || precededBy(targetInterval, e._1))

        // if they dont intersect then resources are eligible
        (acc._1 ::: e._2, acc._2 diff e._2)
      else
        (acc._1, acc._2 diff e._2)
    })

    result._1 ::: result._2

  /**
   * Generates a resource allocation for a predefined viva interval.
   *
   * @param resourceFlag      indicates the type of resource to allocate 'T' for teacher or 'E' for external
   * @param eligibleResources the list of eligible resources to allocate
   * @param requiredAmount    the amount of resources needed for allocation
   * @param currentIndex      the current index of the resource type
   * @return (list of allocated resources, list of generated resources) wrapped in a Gen
   */
  def genResourceAllocationForInterval(resourceFlag: String, eligibleResources: List[String], requiredAmount: Int,
                                       currentIndex: Int): Gen[(List[String], List[String])] =

    val amountToGen = requiredAmount - eligibleResources.size

    @tailrec
    def genExtraResources(generated: List[String], amountToGen: Int, index: Int): List[String] =
      if amountToGen <= 0
      then generated
      else genExtraResources(s"$resourceFlag$index" +: generated, amountToGen - 1, index + 1)

    val extraResources = genExtraResources(List(), amountToGen, currentIndex)
    Gen.pick(requiredAmount, eligibleResources ::: extraResources).flatMap(e => Gen.const((e.toList, extraResources)))

  // The following fold behaves like this:
  // acc._1 is 'List[String]' -> refers to the list of all available resources
  // acc._2 is 'List[(TimeInterval, List[String])' -> refers to the output of the function where each time interval has
  // its respective resources allocated
  def genResourceAllocationForSetOfIntervals(resources: List[String], vivaIntervals: List[TimeInterval]): Gen[(List[String], List[(TimeInterval, List[String])])] =
    val numOfAvailableTeachers = resources.count(r => r.matches("^T"))
    val numOfAvailableExternals = resources.count(r => r.matches("^E"))

    vivaIntervals.foldLeft(Gen.const((List[String](), List[(TimeInterval, List[String])]())))((acc, e) => {
      acc.flatMap(innerAcc => {
        val eligibleResources = findEligibleResources(e, resources, innerAcc._2)
        val eligibleTeachers = eligibleResources.filter(r => r.matches("^T"))
        val eligibleExternals = eligibleResources.filter(r => r.matches("^E"))

        for {
          numOfTeachersToAllocate <- Gen.chooseNum(2, 10)
          teacherAllocation <- genResourceAllocationForInterval("T", eligibleTeachers, numOfTeachersToAllocate, numOfAvailableTeachers)
          numOfExternalsToAllocate <- Gen.chooseNum(0, 5)
          externalAllocation <- genResourceAllocationForInterval("E", eligibleExternals, numOfExternalsToAllocate, numOfAvailableExternals)
        } yield (innerAcc._1 ::: teacherAllocation._2 ::: externalAllocation._2,
          (e, teacherAllocation._1 ::: externalAllocation._1) +: innerAcc._2)
      })
    })

  def genVivas(vivaIntervals: List[TimeInterval]): Gen[List[Viva]] = ???

  def genAgenda(): Gen[Agenda] =
    for {
      numOfVivas <- Gen.chooseNum(AGENDA_VIVAS_MIN, AGENDA_VIVAS_MAX)
      globalDuration <- genDuration
      globalTimeInterval <- genGlobalIntervalTime(globalDuration)
      vivaDuration <- genDurationWithCeiling(globalDuration)
      vivaIntervals <- genVivaIntervals(numOfVivas)
      vivas <- genVivas(vivaIntervals)
      agenda <- transformResultIntoGen(Agenda.from(vivaDuration, vivas))
    } yield agenda