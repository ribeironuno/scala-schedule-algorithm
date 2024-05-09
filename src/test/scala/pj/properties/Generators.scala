package pj.properties

import org.scalacheck.Gen
import pj.domain.*
import pj.domain.DomainError.*
import pj.domain.SimpleTypes.*
import pj.domain.services.IntervalService.{meets, metBy, precededBy, precedes}

import java.time.{LocalDateTime, ZoneOffset}
import scala.annotation.tailrec
import scala.collection.immutable.Set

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
  val TEACHERS_PER_VIVA_MAX = 5
  val EXTERNALS_PER_VIVA_MIN = 1
  val EXTERNALS_PER_VIVA_MAX = 5
  val AGENDA_TEACHERS_MIN = 2
  val AGENDA_TEACHERS_MAX = 10
  val AGENDA_EXTERNALS_MIN = 2
  val AGENDA_EXTERNALS_MAX = 15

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
   */
  def genResourceId(isTeacher: Boolean): Gen[ResourceId] =
    val prefix = if (isTeacher) "T" else "E"

    for {
      num <- Gen.chooseNum(RESOURCE_ID_MIN, RESOURCE_ID_MAX)
      rid <- transformResultIntoGen(ResourceId.from(prefix + "%03d".format(num)))
    } yield rid

  /**
   * Generates a set of unique ResourceIds
   *
   * @param isTeacher defines if the resource to generate is a teacher or an external
   * @param size      the number of unique ResourceIds to generate
   */
  def genResourceIds(isTeacher: Boolean, size: Int): Gen[Set[ResourceId]] =
    def genUniqueResourceId(existingIds: Set[ResourceId]): Gen[ResourceId] =
      genResourceId(isTeacher).flatMap { id =>
        if (existingIds.contains(id)) genUniqueResourceId(existingIds)
        else Gen.const(id)
      }

    def loop(n: Int, acc: Set[ResourceId]): Gen[Set[ResourceId]] =
      if (n <= 0) Gen.const(acc)
      else genUniqueResourceId(acc).flatMap(id => loop(n - 1, acc + id))

    loop(size, Set.empty)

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
   * Generates a VivaTitle
   *
   */
  def genVivaTitle: Gen[VivaTitle] =
    for {
      charsLen <- Gen.chooseNum(VIVA_TITLE_LENGTH_MIN, VIVA_TITLE_LENGTH_MAX)
      chars <- Gen.listOfN(charsLen, Gen.alphaLowerChar)
      vt <- transformResultIntoGen(VivaTitle.from(chars.mkString))
    } yield vt

  /**
   * Generates a set of unique VivaTitles
   *
   * @param size the number of unique VivaTitles to generate
   */
  def genVivaTitles(size: Int): Gen[Set[VivaTitle]] =
    def genUniqueVivaTitle(existingTitles: Set[VivaTitle]): Gen[VivaTitle] =
      genVivaTitle.flatMap { title =>
        if (existingTitles.contains(title)) genUniqueVivaTitle(existingTitles)
        else Gen.const(title)
      }

    def loop(n: Int, acc: Set[VivaTitle]): Gen[Set[VivaTitle]] =
      if (n <= 0) Gen.const(acc)
      else genUniqueVivaTitle(acc).flatMap(title => loop(n - 1, acc + title))

    loop(size, Set.empty)

  /**
   * Generates a VivaStudent
   *
   */
  def genVivaStudent: Gen[VivaStudent] =
    for {
      charsLen <- Gen.chooseNum(VIVA_STUDENT_LENGTH_MIN, VIVA_STUDENT_LENGTH_MAX)
      chars <- Gen.listOfN(charsLen, Gen.alphaLowerChar)
      vs <- transformResultIntoGen(VivaStudent.from(chars.mkString))
    } yield vs

  /**
   * Generates a set of unique VivaStudents
   *
   * @param size the number of unique VivaStudents to generate
   */
  def genVivaStudents(size: Int): Gen[Set[VivaStudent]] =
    def genUniqueVivaStudent(existingStudents: Set[VivaStudent]): Gen[VivaStudent] =
      genVivaStudent.flatMap { student =>
        if (existingStudents.contains(student)) genUniqueVivaStudent(existingStudents)
        else Gen.const(student)
      }

    def loop(n: Int, acc: Set[VivaStudent]): Gen[Set[VivaStudent]] =
      if (n <= 0) Gen.const(acc)
      else genUniqueVivaStudent(acc).flatMap(student => loop(n - 1, acc + student))

    loop(size, Set.empty)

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
  def genExternal(intervalList: List[TimeInterval], rids: List[Resource]): Gen[External] =
    for {
      id <- genResourceId(false)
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
  def genTeacher(intervalList: List[TimeInterval], rids: List[Resource]): Gen[Teacher] =
    for {
      id <- genResourceId(true)
      name <- genResourceName
      availabilities <- genAvailabilities(intervalList)

      teacher <- transformResultIntoGen(Teacher.from(id, name, availabilities))
    } yield teacher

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

  /**
   * Generates a valid resource allocation for each predefined viva interval.
   *
   * @param resources     the list of available resources (the execution of this function can add new resources if
   *                      needed with the purpose of making the allocation possible and valid)
   * @param vivaIntervals the list of predefined viva intervals
   * @return (list of available resources, resources per each predefined viva interval) wrapped in a Gen
   */
  def genResourceAllocationForSetOfIntervals(resources: List[String], vivaIntervals: List[TimeInterval]): Gen[(List[String], List[(TimeInterval, List[String])])] =
    val numOfAvailableTeachers = resources.count(r => r.matches("^T.*"))
    val numOfAvailableExternals = resources.count(r => r.matches("^E.*"))

    /*
      The following fold behaves like this:
      acc._1 is 'List[String]' -> refers to the list of all available resources
      acc._2 is 'List[(TimeInterval, List[String])' -> refers to the output of the function where each time interval has
      its respective resources allocated
     */
    vivaIntervals.foldLeft(Gen.const((resources, List[(TimeInterval, List[String])]())))((acc, e) => {
      acc.flatMap(innerAcc => {
        val eligibleResources = findEligibleResources(e, resources, innerAcc._2)
        val eligibleTeachers = eligibleResources.filter(r => r.matches("^T.*"))
        val eligibleExternals = eligibleResources.filter(r => r.matches("^E.*"))

        for {
          numOfTeachersToAllocate <- Gen.chooseNum(2, TEACHERS_PER_VIVA_MAX)
          teacherAllocation <- genResourceAllocationForInterval("T", eligibleTeachers, numOfTeachersToAllocate, numOfAvailableTeachers + 1)
          numOfExternalsToAllocate <- Gen.chooseNum(EXTERNALS_PER_VIVA_MIN, EXTERNALS_PER_VIVA_MAX)
          externalAllocation <- genResourceAllocationForInterval("E", eligibleExternals, numOfExternalsToAllocate, numOfAvailableExternals + 1)
        } yield (innerAcc._1 ::: teacherAllocation._2 ::: externalAllocation._2,
          (e, teacherAllocation._1 ::: externalAllocation._1) +: innerAcc._2)
      })
    })

  /**
   * Generates a viva jury given a list of resources. This method distributes the allocated resources randomly by the
   * viva jury roles, guaranteeing that the jury will be valid.
   *
   * @param resources the list of resources that will be part of the jury
   * @return a viva jury
   */
  def genVivaJury(resources: List[Resource]): Gen[VivaJury] =
    val teachers = resources.collect { case t: Teacher => t }
    val externals = resources.collect { case e: External => e }

    val jury = for {
      president <- Gen.pick(1, teachers).flatMap(seq => seq.headOption.fold(Gen.fail)(Gen.const))
      advisor <- Gen.pick(1, teachers diff List(president)).flatMap(seq => seq.headOption.fold(Gen.fail)(Gen.const))
      numOfCoAdvisorTeachers <- Gen.chooseNum(0, teachers.size - 2)
      numOfCoAdvisorExternals <- Gen.chooseNum(0, externals.size)
      tCoAdvisors <- Gen.pick(numOfCoAdvisorTeachers, teachers diff List(president, advisor))
      eCoAdvisors <- Gen.pick(numOfCoAdvisorExternals, externals)
      numOfSupervisors <- Gen.chooseNum(0, externals.size - numOfCoAdvisorExternals)
      supervisors <- Gen.pick(numOfSupervisors, externals diff eCoAdvisors)
    } yield VivaJury.from(president, advisor, tCoAdvisors.toList ::: eCoAdvisors.toList, supervisors.toList)

    jury.flatMap(jury => jury.fold(_ => Gen.fail, jury => jury))


  /**
   * Builds a list of raw resources.
   *
   * @param resourceFlag the resource flag indicating if it's teacher or external
   * @param counter the number of resources to generate
   * @return the list of raw resources
   */
  def buildResources(resourceFlag: String, counter: Int): List[String] =
    @tailrec
    def loop(resources: List[String], counter: Int): List[String] =
      if counter <= 0
      then resources
      else loop(s"$resourceFlag$counter" +: resources, counter - 1)

    loop(List(), counter)

  /**
   * Filters the intervals keeping only the ones for which the resource was allocated.
   *
   * @param resource the resource
   * @param allocation the allocation fo resources
   * @return the list of intervals for which the resource was allocated
   */
  def filterIntervals(resource: String, allocation: List[(TimeInterval, List[String])]): List[TimeInterval] =
    allocation.foldLeft(List[TimeInterval]())((acc, e) => {
      if e._2.contains(resource)
      then e._1 +: acc
      else acc
    })

  /**
   * Generates a list of valid vivas.
   *
   * @param vivaIntervals        the set of predefined intervals for which the vivas will occur
   * @param numOfAgendaTeachers  the number of available teachers (this value may not correlate to the output if the
   *                             number of teachers is not enough to make the agenda valid)
   * @param numOfAgendaExternals the number of available externals (this value may not correlate to the output if the
   *                             number of externals is not enough to make the agenda valid)
   * @return a list of vivas
   */
  def genVivas(vivaIntervals: List[TimeInterval], numOfAgendaTeachers: Int, numOfAgendaExternals: Int): Gen[List[Viva]] =
    val resources = buildResources("T", numOfAgendaTeachers) ::: buildResources("E", numOfAgendaExternals)

    for {
      rawResourcesAllocation <- genResourceAllocationForSetOfIntervals(resources, vivaIntervals)
      resources <- rawResourcesAllocation._1.foldLeft(Gen.const(Map[String, Teacher | External]()))((acc, e) => {
        if e.matches("^T")
        then acc.flatMap(innerAcc => genTeacher(filterIntervals(e, rawResourcesAllocation._2), innerAcc.values.toList).flatMap(r => innerAcc + (e -> r)))
        else acc.flatMap(innerAcc => genExternal(filterIntervals(e, rawResourcesAllocation._2), innerAcc.values.toList).flatMap(r => innerAcc + (e -> r)))
      })
      resourcesAllocation <- rawResourcesAllocation._2.foldLeft(Gen.const(List[(TimeInterval, List[Resource])]()))((acc, e) => {
        acc.flatMap(innerAcc => {
          (e._1, e._2.foldLeft(List[Resource]())((acc, e) => resources.get(e).fold(acc)(r => r +: acc))) +: innerAcc
        })
      })
      vivas <- resourcesAllocation.foldLeft(Gen.const(List[Viva]()))((acc, e) => {
        acc.flatMap(innerAcc => {
          for {
            title <- genVivaTitle
            student <- genVivaStudent
            jury <- genVivaJury(e._2)
          } yield Viva(title, student, jury) +: innerAcc
        })
      })
    } yield vivas

  /**
   * Generates a valid agenda
   *
   * @return the agenda
   */
  def genAgenda(): Gen[Agenda] =
    for {
      numOfVivas <- Gen.chooseNum(AGENDA_VIVAS_MIN, AGENDA_VIVAS_MAX)
      globalDuration <- genDuration
      globalTimeInterval <- genGlobalIntervalTime(globalDuration)
      vivaDuration <- genDurationWithCeiling(globalDuration)
      vivaIntervals <- Gen.listOfN(numOfVivas, genVivaIntervalTimeOf(globalTimeInterval, vivaDuration))
      numOfAgendaTeachers <- Gen.chooseNum(AGENDA_TEACHERS_MIN, AGENDA_TEACHERS_MAX)
      numOfAgendaExternals <- Gen.chooseNum(AGENDA_EXTERNALS_MIN, AGENDA_EXTERNALS_MAX)
      vivas <- genVivas(vivaIntervals, numOfAgendaTeachers, numOfAgendaExternals)
      agenda <- transformResultIntoGen(Agenda.from(vivaDuration, vivas))
    } yield agenda