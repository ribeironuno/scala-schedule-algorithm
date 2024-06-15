package pj.domain.schedule

import pj.domain.SimpleTypes.IntervalDateTime
import pj.domain.services.IntervalService
import pj.domain.services.IntervalService.isInnerInterval
import pj.domain.services.ListService.sequence
import pj.domain.{DomainError, Result, TimeInterval, Viva}

import scala.xml.Elem
import pj.domain.{Result, TimeInterval, Viva}
import pj.domain.SimpleTypes.{IntervalDateTime, VivaDuration}
import pj.domain.services.IntervalService

import scala.annotation.tailrec


object ScheduleMS03 extends Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation  
  def create(xml: Elem): Result[Elem] = ???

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