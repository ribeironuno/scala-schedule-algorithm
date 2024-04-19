package pj.domain.services

import pj.domain.{AvailabilityAgenda, AvailabilitySchedule, Interval, Result, TimeInterval, VivaJury}
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, ResourceId, SchedulePreference, VivaDuration}
import pj.domain.DomainError.*
import pj.domain.services.IntervalService.*
import pj.domain.services.ListService.sortList

import scala.annotation.tailrec

object ScheduleService:

  /**
   * Finds all the possible intersections between two lists of availabilities
   *
   * @param a a list of availabilities
   * @param b a list of availabilities
   * @param d the vivas duration
   * @param last flag that indicates if it's the last list, meaning that there is no need to calculate intersections after
   *             finding the first one
   * @return list of all intersections between two lists of availabilities
   */
  private def intersections(a: List[AvailabilitySchedule], b: List[AvailabilitySchedule],
                            d: VivaDuration, last: Boolean): List[AvailabilitySchedule] =

    /**
     * Calculates a possible intersection between the 'e' and 'h' availabilities and transforms the fold accumulators by
     * appending the possible intersection to acc1 and dropping the 'h' from the acc2 if this can't be intersected with
     * the following fold elements
     *
     * @param e the fold element
     * @param h the element to intersect with 'e'
     * @param acc1 list of intersections
     * @param acc2 list of elements to intersect with
     * @return the transformed 'acc1' and 'acc2'
     */
    def iter(e: AvailabilitySchedule, h: AvailabilitySchedule, acc1: List[AvailabilitySchedule],
             acc2: List[AvailabilitySchedule]): (List[AvailabilitySchedule], List[AvailabilitySchedule]) =

      def buildIntersection(s: IntervalDateTime, e: IntervalDateTime, p: SchedulePreference): Option[AvailabilitySchedule] =
        TimeInterval.from(s, e).fold(_ => None, i => Some(AvailabilitySchedule(i, p)))

      def calculateIntersection(a: AvailabilitySchedule, b: AvailabilitySchedule): Option[AvailabilitySchedule] =
        if (precedes(a, b) || meets(a, b) || metBy(a, b) || precededBy(a, b))
          None
        else if (overlaps(a, b) && d.fitsInto(b.start, a.end))
          buildIntersection(b.start, a.end, a.preference + b.preference)
        else if ((finishedBy(a, b) || contains(a, b) || IntervalService.equals(a, b) || startedBy(a, b)) && d.fitsInto(b.start, b.end))
          Some(AvailabilitySchedule(b.timeInterval, a.preference + b.preference))
        else if ((starts(a, b) || during(a, b) || finishes(a, b)) && d.fitsInto(a.start, a.end))
          Some(AvailabilitySchedule(a.timeInterval, a.preference + b.preference))
        else if (overlappedBy(a, b) && d.fitsInto(a.start, b.end))
          buildIntersection(a.start, b.end, a.preference + b.preference)
        else None

      // a finishes after b
      def excludeFromNextIteration(a: Interval, b: Interval): Boolean =
        a.end.isAfter(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // b.end - a.end < duration (40<30)

      val intersection = for {
        intersection <- calculateIntersection(e, h)
      } yield intersection

      if (excludeFromNextIteration(e, h))
        intersection match
          case Some(x) => (acc1 ::: List(x), acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(07h45, 12h00)
          case _ => (acc1, acc2.filter(e => e != h)) // e=(08h00, 12h00)  h=(06h45, 07h00)
      else
        intersection match // not break and not exclude never happens
          case Some(x) => (acc1 ::: List(x), acc2) // e=(08h00, 12h00)  h=(11h00, 14h00)
          case _ => (acc1, acc2) // e=(08h00, 12h00)  h=(12h00, 14h00)

    // a finishes before b
    def break(a: Interval, b: Interval): Boolean =
      a.end.isBefore(b.end) || a.end.isEqual(b.end) || !d.fitsInto(a.end, b.end) // a.end - b.end < duration (40<30)

    /**
     * Transforms the fold accumulators along the calculation of intersections between the 'e' and 'acc2' elements
     *
     * @param e the element that is being intersected with the 'acc2' elements
     * @param acc1 the list of found intersections between 'e' and 'acc2' elements
     * @param acc2 the list of elements to be intersected with 'e'
     * @return the transformed fold accumulators
     */
    @tailrec
    def loop(e: AvailabilitySchedule, acc1: List[AvailabilitySchedule],
             acc2: List[AvailabilitySchedule]): (List[AvailabilitySchedule], List[AvailabilitySchedule]) =

      acc2 match
        case _ if last && acc1.nonEmpty => (acc1, acc2) // if its the last list and has found at least one intersection
        case h :: Nil => iter(e, h, acc1, acc2)
        case h :: t =>
          if (break(e, h)) iter(e, h, acc1, acc2) // finds the intersections and breaks the loop
          else // recursive call
            val iterOutput = iter(e, h, acc1, acc2)  
            loop(e, iterOutput._1, iterOutput._2)
        case _ => (acc1, acc2)

    /**
     * Iterates the list a over the list b and carries the found intersections between the two lists and a possible
     * shortened list b if the next fold element is impossible to intersect with the dropped elements
     */
    a.foldLeft((List[AvailabilitySchedule](), b))((acc, e) => {
      val lists = loop(e, acc._1, acc._2)
      (lists._1, lists._2)
    })._1

  /**
   * Finds all the possible availabilities for which a viva can occur
   *
   * @param a the list of availabilities to iterate over
   * @param i the list of availabilities to intersect with 'a'
   * @param d the vivas duration
   * @return all possible availabilities for which a viva can occur
   */
  @tailrec
  private def intersectionsRecursive(a: List[List[AvailabilitySchedule]], i: List[AvailabilitySchedule],
                                     d: VivaDuration): List[AvailabilitySchedule] =
    a match
      case h :: Nil => intersections(i, h, d, true) // true is used to notify that it's the last list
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
   * @param d the vivas duration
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
        buildAvailabilityAgenda(i.start, itr.start, i.preference).fold(e => List(), a => List(a)
          .filter(a => duration.fitsInto(a.start, a.end)))
      case (false, true) =>
        buildAvailabilityAgenda(itr.end, i.end, i.preference).fold(e => List(), a => List(a)
          .filter(a => duration.fitsInto(a.start, a.end)))
      case _ => List()

  /**
   * Rebuilds the availabilities map with the updated availabilities
   *
   * @param i the interval where a viva will take place
   * @param hm the previous map version
   * @param duration the vivas duration
   * @return the rebuilt map
   */
  def rebuildAvailabilitiesMap(i: Interval, jury: VivaJury, hm: Map[ResourceId, List[AvailabilityAgenda]], duration: VivaDuration): Map[ResourceId, List[AvailabilityAgenda]] =
    hm.flatten((r, a) => Map(r -> a.foldLeft(List[AvailabilityAgenda]())((acc, e) => {
      val intervalIsNotEligible = !IntervalService.contains(e, i) && !IntervalService.finishedBy(e, i) && !IntervalService.equals(e, i) &&
        !IntervalService.startedBy(e, i)

      val resourceIsNotEligible = !(jury.president :: jury.advisor :: jury.coAdvisors ::: jury.supervisors).exists(re => re.rId.equals(r))

      if (intervalIsNotEligible || resourceIsNotEligible)
        acc ::: List(e)
      else
        sortList(removeTimeIntervalFromInterval(e, i, duration) ::: acc)
    }))).toMap