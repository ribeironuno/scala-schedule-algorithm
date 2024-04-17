package pj.domain.services

import pj.domain.DomainError.InvalidTimeInterval
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, ResourceId, SchedulePreference, VivaDuration}
import pj.domain.{AvailabilityAgenda, AvailabilitySchedule, DomainError, Interval, Resource, Result, TimeInterval}
import pj.domain.services.ListService.*

import scala.annotation.tailrec
import scala.collection.immutable.HashMap

object IntervalService:

  def precedes(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isBefore(b.start)

  def meets(a: Interval, b: Interval): Boolean = a.end.isEqual(b.start)

  def overlaps(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isAfter(b.start) && b.end.isAfter(a.end)

  def finishedBy(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isEqual(b.end)

  def contains(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isAfter(b.end)

  def starts(a: Interval, b: Interval): Boolean = a.start.isEqual(b.start) && a.end.isBefore(b.end)

  def equals(a: Interval, b: Interval): Boolean = a.start.isEqual(b.start) && a.end.isEqual(b.end)

  //converse
  def startedBy(a: Interval, b: Interval): Boolean = starts(b, a)

  def during(a: Interval, b: Interval): Boolean = contains(b, a)

  def finishes(a: Interval, b: Interval): Boolean = finishedBy(b, a)

  def overlappedBy(a: Interval, b: Interval): Boolean = overlaps(b, a)

  def metBy(a: Interval, b: Interval): Boolean = meets(b, a)

  def precededBy(a: Interval, b: Interval): Boolean = precedes(b, a)

  /**
   * Given a list of Intervals, checks if they have intersections conflicts.
   * E.g: A(10h00-11h00), B(10h30-11h00) -> has conflicts
   * E.g: A(10h00-11h00), B(11h00-12h00) -> doesn't has conflicts
   *
   * @param intervalList List of intervals
   * @return Boolean saying if has or not conflicts
   */
  def hasIntersectionsConflicts(intervalList: List[Interval]): Boolean =
    val orderedList = ListService.orderList(intervalList)
    val hasInvalidIntervals: Boolean = orderedList.sliding(2).exists:
      case List(a, b) => !IntervalService.precedes(a, b)
      case List(_) => false // only one element
      case _ => false // empty list

    hasInvalidIntervals

  def findIntersections(a: List[Interval], b: List[Interval], d: VivaDuration): List[Interval] =

    def iter(e: Interval, h: Interval, acc1: List[Interval], acc2: List[Interval]): (List[Interval], List[Interval]) =

      def calculateIntersection(a: Interval, b: Interval): Result[Interval] =
        if (precedes(a, b) || meets(a, b) || metBy(a, b) || precededBy(a, b)) Left(DomainError.ImpossibleIntersection(""))
        else if (overlaps(a, b) && d.fitsInto(b.start, a.end)) TimeInterval.from(b.start, a.end)
        else if ((finishedBy(a, b) || contains(a, b) || equals(a, b) || startedBy(a, b)) && d.fitsInto(b.start, b.end)) Right(b)
        else if ((starts(a, b) || during(a, b) || finishes(a, b)) && d.fitsInto(a.start, a.end)) Right(a)
        else if (overlappedBy(a, b) && d.fitsInto(a.start, b.end)) TimeInterval.from(a.start, b.end)
        else Left(DomainError.ImpossibleIntersection(""))

      // a acaba depois de b
      def excludeFromNextIteration(a: Interval, b: Interval): Boolean =
        a.end.isAfter(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // b.end - a.end < duration (40<30)

      val intersection = for {
        intersection <- calculateIntersection(e, h)
      } yield intersection

      if (excludeFromNextIteration(e, h))
        intersection match
          case Right(x) => (x +: acc1, acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(07h45, 12h00)
          case _ => (acc1, acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(06h45, 07h00)
      else
        intersection match // todo: problema -> nao dar break e não excluir da proxima iteração
          case Right(x) => (x +: acc1, acc2) // e=(08h00, 12h00)  h=(11h00, 14h00)
          case _ => (acc1, acc2) // e=(08h00, 12h00)  h=(12h00, 14h00)

    // a acaba antes de b
    def break(a: Interval, b: Interval): Boolean =
      a.end.isBefore(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // a.end - b.end < duration (40<30)

    @tailrec
    def loop(e: Interval, acc1: List[Interval], acc2: List[Interval]): (List[Interval], List[Interval]) =
      acc2 match
        case h :: Nil => iter(e, h, acc1, acc2)
        case h :: t =>
          if (break(e, h)) iter(e, h, acc1, acc2)
          else loop(e, iter(e, h, acc1, acc2)._1, iter(e, h, acc1, acc2)._2) // todo: perguntar se existe problema em chamar duas vezes o iter
        case _ => (acc1, acc2)

    a.foldLeft((List[Interval](), b))((acc, e) => {
      val lists = loop(e, acc._1, acc._2)
      (lists._1, lists._2)
    })._1

  private def buildAvailabilityAgenda(idt1: IntervalDateTime, idt2: IntervalDateTime, sp: AvailabilityAgendaPreference): Result[AvailabilityAgenda] =
    TimeInterval.from(idt1, idt2).fold(e => Left(InvalidTimeInterval("Invalid Time Interval")), i => Right(AvailabilityAgenda(i, sp)))

  private def removeTimeIntervalFromInterval(i: AvailabilityAgenda, itr: Interval): List[AvailabilityAgenda] =
    (itr.start.isAfter(i.start), itr.end.isBefore(i.end)) match
      case (true, true) =>
        val x = for {
          ti1 <- buildAvailabilityAgenda(i.start, itr.start, i.preference)
          ti2 <- buildAvailabilityAgenda(itr.end, i.end, i.preference)
        } yield List(ti1, ti2)
        x.fold(e => List(), l => l)
      case (true, false) =>
        buildAvailabilityAgenda(i.start, itr.start, i.preference).fold(e => List(), a => List(a))
      case (false, true) =>
        buildAvailabilityAgenda(itr.end, i.end, i.preference).fold(e => List(), a => List(a))
      case _ => List()

  def rebuildMap(i: Interval, hm: HashMap[ResourceId, List[AvailabilityAgenda]]): Map[ResourceId, List[AvailabilityAgenda]] =
    hm.flatten((r, a) => Map(r -> a.foldLeft(List[AvailabilityAgenda]())((acc, e) => {
      if (IntervalService.contains(e, i))
        e +: acc
      else
        removeTimeIntervalFromInterval(e, i) ::: acc
    }))).toMap