package pj.domain.services

import pj.domain.{AvailabilityAgenda, AvailabilitySchedule, Interval, Result, TimeInterval}
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, ResourceId, SchedulePreference, VivaDuration}
import pj.domain.DomainError.*
import pj.domain.services.IntervalService.*
import pj.domain.services.ListService.sortList

import scala.annotation.tailrec

object ScheduleService:
  private def intersections(a: List[AvailabilitySchedule], b: List[AvailabilitySchedule],
                            d: VivaDuration, last: Boolean): List[AvailabilitySchedule] =

    def iter(e: AvailabilitySchedule, h: AvailabilitySchedule, acc1: List[AvailabilitySchedule],
             acc2: List[AvailabilitySchedule]): (List[AvailabilitySchedule], List[AvailabilitySchedule]) =

      def buildIntersection(s: IntervalDateTime, e: IntervalDateTime, p: SchedulePreference): Result[AvailabilitySchedule] =
        TimeInterval.from(s, e).fold(_ => Left(ImpossibleIntersection(???)),
          i => Right(AvailabilitySchedule(i, p)))

      def calculateIntersection(a: AvailabilitySchedule, b: AvailabilitySchedule): Result[AvailabilitySchedule] =
        if (precedes(a, b) || meets(a, b) || metBy(a, b) || precededBy(a, b))
          Left(ImpossibleIntersection(""))
        else if (overlaps(a, b) && d.fitsInto(b.start, a.end))
          buildIntersection(b.start, a.end, a.preference + b.preference)
        else if ((finishedBy(a, b) || contains(a, b) || IntervalService.equals(a, b) || startedBy(a, b)) && d.fitsInto(b.start, b.end))
          Right(AvailabilitySchedule(b.timeInterval, a.preference + b.preference))
        else if ((starts(a, b) || during(a, b) || finishes(a, b)) && d.fitsInto(a.start, a.end))
          Right(AvailabilitySchedule(a.timeInterval, a.preference + b.preference))
        else if (overlappedBy(a, b) && d.fitsInto(a.start, b.end))
          buildIntersection(a.start, b.end, a.preference + b.preference)
        else Left(ImpossibleIntersection("")) // todo: perguntar se este erro pode não ter mensagem

      // a acaba depois de b
      def excludeFromNextIteration(a: Interval, b: Interval): Boolean =
        a.end.isAfter(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // b.end - a.end < duration (40<30)

      val intersection = for {
        intersection <- calculateIntersection(e, h)
      } yield intersection

      if (excludeFromNextIteration(e, h))
        intersection match
          case Right(x) => (acc1 ::: List(x), acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(07h45, 12h00)
          case _ => (acc1, acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(06h45, 07h00)
      else
        intersection match // todo: problema -> nao dar break e não excluir da proxima iteração
          case Right(x) => (acc1 ::: List(x), acc2) // e=(08h00, 12h00)  h=(11h00, 14h00)
          case _ => (acc1, acc2) // e=(08h00, 12h00)  h=(12h00, 14h00)

    // a acaba antes de b
    def break(a: Interval, b: Interval): Boolean =
      a.end.isBefore(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // a.end - b.end < duration (40<30)

    @tailrec
    def loop(e: AvailabilitySchedule, acc1: List[AvailabilitySchedule],
             acc2: List[AvailabilitySchedule]): (List[AvailabilitySchedule], List[AvailabilitySchedule]) =

      acc2 match
        case _ if last && acc1.nonEmpty => (acc1, acc2)
        case h :: Nil => iter(e, h, acc1, acc2)
        case h :: t =>
          if (break(e, h)) iter(e, h, acc1, acc2)
          else loop(e, iter(e, h, acc1, acc2)._1, iter(e, h, acc1, acc2)._2) // todo: perguntar se existe problema em chamar duas vezes o iter
        case _ => (acc1, acc2)

    a.foldLeft((List[AvailabilitySchedule](), b))((acc, e) => {
      val lists = loop(e, acc._1, acc._2)
      (lists._1, lists._2)
    })._1

  @tailrec
  private def intersectionsRecursive(a: List[List[AvailabilitySchedule]], i: List[AvailabilitySchedule],
                                     d: VivaDuration): List[AvailabilitySchedule] =
    a match
      case h :: Nil => intersections(i, h, d, true)
      case h :: t => intersectionsRecursive(t, intersections(i, h, d, false), d)
      case _ => i

  /**
   * Converts AvailabilityAgenda to AvailabilitySchedule
   *
   * @param a the AvailabilityAgenda
   * @return the AvailabilitySchedule
   */
  private def parseAvailabilityAgenda(a: AvailabilityAgenda) = AvailabilitySchedule(a.timeInterval, a.preference.to())

  /**
   * Finds the earliest time interval for which a viva can occur
   *
   * @param a all availabilities of the viva's resources
   * @param d the viva duration
   * @return a possible time interval for which the viva can occur
   */
  def scheduleViva(a: List[List[AvailabilityAgenda]], d: VivaDuration): Result[AvailabilitySchedule] =
    val availabilities = a.map(a => a.map(a => parseAvailabilityAgenda(a)))

    val intersections = availabilities.headOption match
      case Some(x) => Right(intersectionsRecursive(availabilities.drop(1), x, d))
      case _ => Left(ImpossibleSchedule)

    intersections match
      case Right(x) => x.headOption.fold(Left(ImpossibleSchedule))(i => Right(extractEarlierInterval(i, d)))
      case _ => Left(ImpossibleSchedule)

  private def extractEarlierInterval(as: AvailabilitySchedule, d: VivaDuration): AvailabilitySchedule =
    val s = as.start
    val e = as.start.sum(d)
    val ti = for {
      tir <- TimeInterval.from(s, e)
    } yield tir
    ti match
      case Right(i) => AvailabilitySchedule(i, as.preference)
      case Left(e) => as

  private def buildAvailabilityAgenda(idt1: IntervalDateTime, idt2: IntervalDateTime,
                                      sp: AvailabilityAgendaPreference): Result[AvailabilityAgenda] =

    TimeInterval.from(idt1, idt2).fold(e => Left(InvalidTimeInterval("Invalid Time Interval")),
      i => Right(AvailabilityAgenda(i, sp)))

  private def removeTimeIntervalFromInterval(i: AvailabilityAgenda, itr: Interval, duration: VivaDuration): List[AvailabilityAgenda] =
    (itr.start.isAfter(i.start), itr.end.isBefore(i.end)) match
      case (true, true) =>
        val x = for {
          ti1 <- buildAvailabilityAgenda(i.start, itr.start, i.preference)
          ti2 <- buildAvailabilityAgenda(itr.end, i.end, i.preference)
        } yield List(ti1, ti2)
        x.fold(e => List(), l => l.filter(a => duration.fitsInto(a.start, a.end)))
      case (true, false) =>
        buildAvailabilityAgenda(i.start, itr.start, i.preference).fold(e => List(), a => List(a).filter(a => duration.fitsInto(a.start, a.end)))
      case (false, true) =>
        buildAvailabilityAgenda(itr.end, i.end, i.preference).fold(e => List(), a => List(a).filter(a => duration.fitsInto(a.start, a.end)))
      case _ => List()

  def rebuildAvailabilitiesMap(i: Interval, hm: Map[ResourceId, List[AvailabilityAgenda]], duration: VivaDuration): Map[ResourceId, List[AvailabilityAgenda]] =
    hm.flatten((r, a) => Map(r -> a.foldLeft(List[AvailabilityAgenda]())((acc, e) => {
      if (!IntervalService.contains(e, i) && !IntervalService.finishedBy(e, i) && !IntervalService.equals(e, i) && !IntervalService.startedBy(e, i))
        acc ::: List(e)
      else
        sortList(removeTimeIntervalFromInterval(e, i, duration) ::: acc)
    }))).toMap