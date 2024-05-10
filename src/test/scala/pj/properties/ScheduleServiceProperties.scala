package pj.properties

import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Properties, Test}
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, SchedulePreference}
import pj.domain.schedule.ScheduleMS01.execScheduleMS01
import pj.domain.services.IntervalService
import pj.domain.services.IntervalService.*
import pj.domain.*
import pj.properties.Generators.*

class ScheduleServiceProperties extends Properties("ScheduleService"):

  val MIN_SUCCESSFUL_TESTS = 100
  val NUMBER_OF_RESOURCES_TO_GENERATE = 20
  val NUMBER_OF_VIVA_TITLES_TO_GENERATE = 20
  val NUMBER_OF_VIVA_STUDENTS_TO_GENERATE = 20
  val MIN_OBLIGATE_VIVAS = 1
  val MAX_OBLIGATE_VIVAS = 4


  override def overrideParameters(prms: Test.Parameters): Test.Parameters =
    prms.withMinSuccessfulTests(MIN_SUCCESSFUL_TESTS)

  // Resources ---------------------------------------------------------------------------------------------------------

  property("ResourceID must be valid (Teachers)") =
    forAll(genResourceId(true)) { rid =>
      "^T\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceIDs must be unique (Teachers)") =
    forAll(genResourceIds(true, NUMBER_OF_RESOURCES_TO_GENERATE)) { rids =>
      rids.sizeIs == NUMBER_OF_RESOURCES_TO_GENERATE
    }

  property("ResourceID must be valid (Externals)") =
    forAll(genResourceId(false)) { rid =>
      "^E\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceIDs must be unique (Externals)") =
    forAll(genResourceIds(false, NUMBER_OF_RESOURCES_TO_GENERATE)) { rids =>
      rids.sizeIs == NUMBER_OF_RESOURCES_TO_GENERATE
    }

  property("ResourceName must be valid") =
    forAll(genResourceName) { rname =>
      rname.toString.length >= RESOURCE_NAME_LENGTH_MIN && rname.toString.length <= RESOURCE_NAME_LENGTH_MAX
    }

  property("Teacher must have the obligated availabilities plus some extras (at least one more)") =
    forAll({
      for {
        obligateIntervals <- Gen.chooseNum(MIN_OBLIGATE_VIVAS, MAX_OBLIGATE_VIVAS)
        interval <- Gen.listOfN(obligateIntervals, genGlobalIntervalTime())
        teacher <- genTeacher(interval, List())
      } yield (interval, teacher)
    }) { args =>
      val obligateIntervals = args._1
      val teacher = args._2

      val obligateMatchSize = teacher.availabilities.filter(availability =>
        obligateIntervals.exists(i => IntervalService.equals(availability.timeInterval, i))
      ).sizeCompare(obligateIntervals)

      obligateMatchSize <= teacher.availabilities.length
    }

  property("IntervalDateTime has the duration given") =
    forAll({
      for {
        duration <- genDuration
        interval <- genGlobalIntervalTime(duration)
      } yield (duration, interval)
    }) { args =>
      val duration = args._1
      val interval = args._2

      interval.end.toSeconds - interval.start.toSeconds == duration.toSeconds
    }

  property("Availabilities are generated respecting the time intervals given") =
    forAll({
      for {
        intervalNum <- Gen.chooseNum(MIN_OBLIGATE_VIVAS, MAX_OBLIGATE_VIVAS)
        intervalList <- Gen.listOfN(intervalNum, genGlobalIntervalTime())
        availabilities <- genAvailabilities(intervalList)
      } yield (intervalList, availabilities)
    }) { args =>
      val intervalList = args._1
      val availabilities = args._2

      val intervalsFound = availabilities.foldLeft(0)((acc, av) =>
        if intervalList.exists(i => i.start == av.start && i.end == av.end) then acc + 1 else acc)

      intervalsFound == intervalList.length
    }

  // AvailabilityAgendaPreference --------------------------------------------------------------------------------------

  property("AvailabilityAgendaPreference must be valid") =
    forAll(getAvailabilityAgendaPreference) { aap =>
      aap.toString.toInt >= AVAILABILITY_AGENDA_PREFERENCE_MIN && aap.toString.toInt <= AVAILABILITY_AGENDA_PREFERENCE_MAX
    }

  // VivaTitle ---------------------------------------------------------------------------------------------------------

  property("VivaTitle must be valid") =
    forAll(genVivaTitle) { title =>
      title.toString.length >= VIVA_TITLE_LENGTH_MIN && title.toString.length <= VIVA_TITLE_LENGTH_MAX
    }

  property("VivaTitles must be unique") =
    forAll(genVivaTitles(NUMBER_OF_VIVA_TITLES_TO_GENERATE)) { titles =>
      titles.sizeIs == NUMBER_OF_VIVA_TITLES_TO_GENERATE
    }

  // VivaStudent -------------------------------------------------------------------------------------------------------

  property("VivaStudent must be valid") =
    forAll(genVivaStudent) { student =>
      student.toString.length >= VIVA_STUDENT_LENGTH_MIN && student.toString.length <= VIVA_STUDENT_LENGTH_MAX
    }

  property("VivaStudents must be unique") =
    forAll(genVivaStudents(NUMBER_OF_VIVA_STUDENTS_TO_GENERATE)) { students =>
      students.sizeIs == NUMBER_OF_VIVA_STUDENTS_TO_GENERATE
    }

  // VivaDuration ------------------------------------------------------------------------------------------------------

  property("VivaDuration must be valid") =
    forAll(genDuration) { duration =>
      "^\\d{2}:\\d{2}:\\d{2}$".r.matches(duration.toString)
    }

  property("VivaDuration with ceiling must be less than or equal to VivaDuration") =
    forAll(genDuration) { duration =>
      forAll(genDurationWithCeiling(duration)) { durationWithCeiling =>
        duration.toSeconds >= durationWithCeiling.toSeconds
      }
    }

  // IntervalTime ------------------------------------------------------------------------------------------------------


  // Agenda ------------------------------------------------------------------------------------------------------------

  /**
   * Verifies if one AvailabilityAgenda is scheduled to the AvailabilitySchedule provided
   */
  val isAgendaIntervalScheduled: (AvailabilitySchedule, AvailabilityAgenda) => Boolean =
    (scheduleInterval: AvailabilitySchedule, agendaInterval: AvailabilityAgenda) =>
      !starts(scheduleInterval, agendaInterval) &&
        !IntervalService.equals(scheduleInterval, agendaInterval) &&
        !during(scheduleInterval, agendaInterval) &&
        !finishes(scheduleInterval, agendaInterval) &&
        !contains(scheduleInterval, agendaInterval)

  /**
   * Receives an AvailabilitySchedule and returns what is the preference of the corresponding resources' AvailabilityAgenda
   */
  def prefOfResourceScheduleInterval(scheduleInterval: AvailabilitySchedule,
                                     agendaIntervalList: List[AvailabilityAgenda]): Option[AvailabilityAgendaPreference] =
    agendaIntervalList.find(agendaInterval => isAgendaIntervalScheduled(scheduleInterval, agendaInterval)) match
      // Checks if it was found a compatible interval
      case Some(i) => Some(i.preference)
      case None => None

  /**
   * Returns the sum of all viva's resources' preference that matches the AvailabilitySchedule
   */
  def sumPrefVivaAgainstIntervalSchedule(scheduleInterval: AvailabilitySchedule,
                                         agendaViva: Viva): Option[SchedulePreference] =
    val resources = agendaViva.jury.president :: agendaViva.jury.advisor :: agendaViva.jury.coAdvisors ::: agendaViva.jury.supervisors
    resources.foldLeft(Option(SchedulePreference.zero))((accOpt, r) =>
      accOpt.flatMap(acc =>
        prefOfResourceScheduleInterval(scheduleInterval, r.availabilities).map(pref => acc + pref))
    )

  property("The number of scheduled vivas must be equals to the agenda's vivas") =
    forAll(genAgenda()) { agenda => {
      execScheduleMS01(agenda) match
        case Right(schedule) => schedule.scheduledVivas.sizeCompare(agenda.vivas) == 0
        case Left(e) => false
    }
    }

  property("Schedule total preference must always be equals to the sum of all agenda viva's resource's preference") =
    // Calculates the sum of agenda's viva's preferences taking in consideration the intervals already scheduled for each one
    def sumPrefVivasList(scheduleVivaList: List[ScheduleViva], agendaVivaList: List[Viva]): Option[SchedulePreference] =
      scheduleVivaList.foldLeft(Option(SchedulePreference.zero))((accOpt, scheduleViva) =>
        agendaVivaList.find(agendaViva => agendaViva.title == scheduleViva.viva.title) match
          case Some(v) => accOpt.flatMap(acc =>
            sumPrefVivaAgainstIntervalSchedule(scheduleViva.aSchedule, v).map(pref => acc + pref))
          case _ => None)

    forAll(genAgenda()) { agenda => {
      execScheduleMS01(agenda) match
        case Right(schedule) => schedule.preference == sumPrefVivasList(schedule.scheduledVivas, agenda.vivas)
        case Left(e) => false
    }
    }

  property("Schedule total preference must always be equals to the sum of each scheduled viva's preference") =
    forAll(genAgenda()) { agenda => {
      execScheduleMS01(agenda) match
        case Left(e) => false
        case Right(schedule) =>
          val calcPref = schedule.scheduledVivas.foldLeft(SchedulePreference.zero)((acc, scheduleViva) =>
            acc + scheduleViva.aSchedule.preference)
          
          schedule.preference == calcPref
    }
    }

  property("Each schedule viva's info must always be equals to each corresponding agenda viva's info") =
    def sameResources(scheduleJury: VivaJury, agendaJury: VivaJury): Boolean =
      val scheduleResources = scheduleJury.president :: scheduleJury.advisor :: scheduleJury.coAdvisors ::: scheduleJury.supervisors
      val agendaResources = agendaJury.president :: agendaJury.advisor :: agendaJury.coAdvisors ::: agendaJury.supervisors

      val matchesCount = scheduleResources.foldLeft(0)((acc, scheduleResource) =>
        agendaResources.find(ar => ar.rName == scheduleResource.rName && ar.rName == scheduleResource.rName) match
          case Some(_) => acc + 1
          case _ => acc
      )
      matchesCount == scheduleResources.length

    def vivasInfoEquals(scheduleViva: ScheduleViva, agendaViva: Viva): Boolean =
      sumPrefVivaAgainstIntervalSchedule(scheduleViva.aSchedule, agendaViva) match
        case Some(pref) => scheduleViva.viva.title == agendaViva.title &&
          scheduleViva.viva.student == agendaViva.student &&
          sameResources(scheduleViva.viva.jury, agendaViva.jury) &&
          scheduleViva.aSchedule.preference == pref
        case _ => false

    forAll(genAgenda()) { agenda => {
      execScheduleMS01(agenda) match
        case Left(e) => false
        case Right(schedule) =>
          val numValidVivas = schedule.scheduledVivas.foldLeft(0)((acc, scheduleViva) =>
            agenda.vivas.find(agendaViva => agendaViva.title == scheduleViva.viva.title) match
              case Some(agendaViva) => if vivasInfoEquals(scheduleViva, agendaViva) then acc + 1 else acc
              case _ => acc)
          
          numValidVivas == schedule.scheduledVivas.length
    }
    }
