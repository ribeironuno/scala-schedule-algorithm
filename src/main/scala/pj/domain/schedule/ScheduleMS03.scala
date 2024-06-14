package pj.domain.schedule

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