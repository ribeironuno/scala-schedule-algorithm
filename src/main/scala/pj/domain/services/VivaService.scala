package pj.domain.services

import pj.domain.SimpleTypes.SchedulePreference
import pj.domain.services.IntervalService.{meets, metBy, precededBy, precedes}
import pj.domain.{Interval, Result, VivaJury}

object VivaService:

  /*
   * Checks if a specific resource availability includes an interval
   *
   * @param availability the availability
   * @param interval     the interval to check for
   * @return true if the availability includes the interval otherwise false
   */
  def supportsInterval(intervalA: Interval, intervalB: Interval): Boolean =
    !precedes(intervalA, intervalB)
      && !meets(intervalA, intervalB)
      && !metBy(intervalA, intervalB)
      && !precededBy(intervalA, intervalB)

  /**
   * Verifies weather the interval passed as argument is viable for each of the jury's element.
   *
   * @param jury     the viva jury
   * @param interval the interval to check for
   * @return true if the interval is viable otherwise false
   */
  def intervalIsPossible(jury: VivaJury, interval: Interval): Boolean =
  //todo: take in consideration all interceptions
    jury.advisor.availabilities.count(a => supportsInterval(a, interval)) > 0
      && jury.president.availabilities.count(a => supportsInterval(a, interval)) > 0
      && jury.coAdvisors.foldLeft(List[Boolean]())((acc, r) =>
      (r.availabilities.count(a => supportsInterval(a, interval)) > 0) :: acc).count(b => false) == 0
      && jury.supervisors.foldLeft(List[Boolean]())((acc, r) =>
      (r.availabilities.count(a => supportsInterval(a, interval)) > 0) :: acc).count(b => false) == 0


  /**
   * Calculates the sum of the resources preferences to the corresponding time interval
   *
   * @return the total preference
   */
  def getScheduleVivaTotalPreference(vivaJury: VivaJury, interval: Interval): Result[SchedulePreference] =
    ???
//todo: check the chosen interval taking in account all the interceptions
//    p <- jury.president.availabilities.find(a => supportsInterval(a, interval))
//    j <- jury.advisor.availabilities.find(a => supportsInterval(a, interval))
//  } yield p.preference + j.preference +
//    jury.coAdvisors.foldLeft(SchedulePreference.from())((acc, r) => foldPredicate(acc, r)) +
//    jury.supervisors.foldLeft(SchedulePreference.from())((acc, r) => foldPredicate(acc, r))