package pj.domain.schedule

import pj.domain.SimpleTypes.{IntervalDateTime, ResourceId, VivaDuration, VivaTitle}
import pj.domain.services.IntervalService
import pj.domain.services.IntervalService.isInnerInterval
import pj.domain.services.ListService.sequence
import pj.domain.services.ResourcesService.vivaJuryToResourceIdList
import pj.domain.services.ScheduleService.{addVivasToGroups, mergeGroups, parseAvailabilityAgenda, vivasThatHasDirectDependencies}
import pj.domain.xml.{DomainToXML, XMLToDomain}
import pj.domain.{Agenda, AvailabilityAgenda, AvailabilitySchedule, DomainError, Result, ScheduleViva, TimeInterval, Viva, Schedule as ScheduleDomain}

import scala.annotation.tailrec
import scala.xml.Elem

object ScheduleMS03 extends Schedule:

  /**
   * Algorithm entry point of MS3
   *
   * @param xml the xml root element
   * @return the result xml element of the algorithm
   */
  def create(xml: Elem): Result[Elem] =
    val writer = DomainToXML.scheduleToXml("../../schedule.xsd")
    val agenda = XMLToDomain.parseToDomain(xml)

    agenda match
      case Right(a) => execScheduleMS03(a) match
        case Right(sd) => Right(writer(sd))
        case Left(e) => Left(e)
      case Left(e) => Left(e)

  /**
   * Executes the MS03 algorithm given a agenda
   *
   * @param agenda agenda data to process
   * @return a Result with a domain error or the Schedule
   */
  def execScheduleMS03(agenda: Agenda): Result[ScheduleDomain] =

    // obtains the independent and the dependent groups of vivas
    val (dependentGroupVivas, independentVivas) = createSubGroupsOfVivas(agenda.vivas)

    // gets the schedule for all independent vivas
    //val independentOptimizedScheduleVivas = optimizeIndependentVivas(independentVivas)

    ???

  /**
   * Given a list of vivas returns all the vivas divided by dependency/independent groups.
   * One dependent group represents a list of vivas that has dependency, e.g., V1 has shared resources with V2, and by it's turn
   * has dependency with V3, so [V1, V2, V3] is one group.
   *
   * @param vivas the vivas
   * @return list where each entry represents a group of vivas that has resource dependencies between them. Each entry
   *         inside of one group has the viva and the time intervals where it can occur.
   *
   */
  def createSubGroupsOfVivas(vivas: List[Viva]): (List[(Set[Viva], Set[ResourceId])], Set[Viva]) =
    val (vivasDependencyGroup, _, vivasIndependent) = vivas.foldLeft(
      (
        List.empty[(Set[Viva], Set[ResourceId])],
        Set.empty[VivaTitle],
        Set.empty[Viva]
      )
    ) { (acc, viva) =>
      val (groupAcc, vivasThatHasGroup, vivasIndependent) = acc

      // find the vivas that have direct resource dependencies
      val directVivas = vivasThatHasDirectDependencies(viva, vivas.toSet)

      directVivas match
        // case -> no direct dependencies, viva is independent
        case set if set.isEmpty =>
          (groupAcc, vivasThatHasGroup, vivasIndependent + viva)

        // case -> the vivas has direct dependencies
        case directVivas =>
          // filter direct vivas that haven't been grouped yet
          val directVivasWithoutGroup = directVivas.filter(v => !vivasThatHasGroup.contains(v.title))

          // include the current viva if it hasn't been grouped yet
          val allVivasThatNeedGroup = if (!vivasThatHasGroup.contains(viva.title)) directVivasWithoutGroup + viva else directVivasWithoutGroup

          // add vivas to groups
          val updatedGroups = addVivasToGroups(groupAcc, allVivasThatNeedGroup)

          // update vivasThatHasGroup
          val newVivasThatHasGroup = allVivasThatNeedGroup.foldLeft(vivasThatHasGroup) { (acc, newViva) =>
            acc + newViva.title
          }

          // merge groups
          val mergedGroups = mergeGroups(updatedGroups, directVivas, viva, vivaJuryToResourceIdList(viva.jury).toSet)

          (mergedGroups, newVivasThatHasGroup, vivasIndependent)
    }
    (vivasDependencyGroup, vivasIndependent)

  /**
   * Given a list of independent vivas give the optimize ScheduleViva of each one
   *
   * @param vivas list of independent vivas
   * @return list of ScheduleViva
   */
  def optimizeIndependentVivas(vivas: List[(Viva, List[AvailabilityAgenda])]): List[ScheduleViva] =
    vivas.foldLeft(List.empty[ScheduleViva]) { (acc, e) =>
      val (viva, availabilitiesList) = e

      availabilitiesList.sortWith((a, b) => a.preference > b.preference).headOption match
        case Some(availability) =>
          val availabilitySchedule = AvailabilitySchedule(availability.timeInterval, availability.preference.to())
          acc ::: List(ScheduleViva(viva, availabilitySchedule))
        case None =>
          acc
    }

  /**
   * Finds disputed intervals for each Viva based on given time intervals
   *
   * @param vivasWithIntervals the list of tuples where each tuple contains a Viva and its list of possible intervals
   * @return the list of tuples where each tuple contains a Viva and the list of TimeIntervals that match the disputed
   *         intervals
   */
  def findDisputedIntervals(vivasWithIntervals: List[(Viva, List[TimeInterval])]): List[(Viva, List[TimeInterval])] =

    def createIntervalsBasedOnTimes(vivasWithIntervals: List[(Viva, List[TimeInterval])]): Result[List[TimeInterval]] =
      val orderedTimes = vivasWithIntervals.foldLeft(Set.empty[IntervalDateTime]) { (acc, e) =>
        val (_, timeIntervals) = e
        timeIntervals.foldLeft(acc) { (innerAcc, ti) =>
          innerAcc + ti.start + ti.end
        }
      }.toList.sortBy(_.to)

      val resultsList: List[Result[TimeInterval]] = orderedTimes.sliding(2).toList.map { pair =>
        val List(start, end) = pair
        TimeInterval.from(start, end).fold(e => Left(e), ti => Right(ti))
      }

      sequence(resultsList)

    def findIntervalsBasedOnTimesThatMatchesViva(vivaIntervals: List[TimeInterval], intervalsBasedOnTimes: List[TimeInterval]): List[TimeInterval] =
      intervalsBasedOnTimes.filter { interval =>
        vivaIntervals.exists(vivaInterval => isInnerInterval(interval, vivaInterval))
      }

    createIntervalsBasedOnTimes(vivasWithIntervals) match
      case Left(e) => List()
      case Right(intervalsBasedOnTimes) =>
        vivasWithIntervals.foldLeft(List.empty[(Viva, List[TimeInterval])]) { (acc, e) =>
          val (viva, timeIntervals) = e
          acc ::: List((viva, findIntervalsBasedOnTimesThatMatchesViva(timeIntervals, intervalsBasedOnTimes)))
        }

  def intraVivaCombine(vivas: List[(Viva, List[TimeInterval])], duration: VivaDuration): List[(Viva, List[List[TimeInterval]])] =

    @tailrec
    def combine(intervals: List[TimeInterval], acc: List[List[TimeInterval]]): List[List[TimeInterval]] =

      def combinationIsValid(intervals: List[TimeInterval]) =
        val result = for
          head <- intervals.headOption
          last <- intervals.lastOption
        yield duration.fitsInto(last.start, head.end)

        result.fold(false)(r => r)

      @tailrec
      def filterIntervals(intervals: List[TimeInterval], acc: List[TimeInterval]): List[TimeInterval] =
        intervals match
          case Nil => acc
          case h :: t => t.headOption match
            case Some(secondElm) =>
              if (IntervalService.meets(h, secondElm))
                filterIntervals(t, h :: acc)
              else
                h :: acc
            case None => h :: acc

      intervals match
        case Nil => acc
        case h :: t =>
          val filtered = filterIntervals(intervals, List()).reverse

          combine(t, filtered.foldLeft(List[List[TimeInterval]](), List[TimeInterval]())((acc, e) =>
            val combination = e :: acc._2

            if (combinationIsValid(combination))
              (combination :: acc._1, e :: acc._2)
            else
              (acc._1, e :: acc._2)

          )._1 ::: acc)

    vivas.foldLeft(List[(Viva, List[List[TimeInterval]])]())((acc, e) =>
      (e._1, combine(e._2, List[List[TimeInterval]]()).map(_.reverse).reverse) :: acc)