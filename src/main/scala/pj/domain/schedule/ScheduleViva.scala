package pj.domain.schedule

import pj.domain.DomainError.InvalidScheduleViva
import pj.domain.{Availability, Resource, Result, TimeInterval, VivaJury}
import pj.domain.SimpleTypes.*
import pj.domain.schedule.ScheduleViva.supportsInterval

protected final case class ScheduleViva private(title: VivaTitle, student: VivaStudent, jury: VivaJury, 
                                                interval: TimeInterval):
  
  val preference: SchedulePreference = getPreference.fold(SchedulePreference.from())(p => p)

  private def foldPredicate(acc: SchedulePreference, r: Resource) = (for {
    x <- r.availabilities.find(a => supportsInterval(a, interval))
  } yield acc + x.preference).fold(acc)(p => p)

  /**
   * Calculates the sum of the resources preferences to the corresponding time interval
   * 
   * @return the total preference
   */
  private def getPreference: Option[SchedulePreference] = for {
    p <- jury.president.availabilities.find(a => supportsInterval(a, interval))
    j <- jury.advisor.availabilities.find(a => supportsInterval(a, interval))
  } yield p.preference + j.preference +
    jury.coAdvisors.foldLeft(SchedulePreference.from())((acc, r) => foldPredicate(acc, r)) +
    jury.supervisors.foldLeft(SchedulePreference.from())((acc, r) => foldPredicate(acc, r))


object ScheduleViva:
  /**
   * Checks if a specific resource availability includes an interval
   *
   * @param availability the availability
   * @param interval     the interval to check for
   * @return true if the availability includes the interval otherwise false
   */
  private def supportsInterval(availability: Availability, interval: TimeInterval): Boolean =
    !availability.precedes(interval) && !availability.meets(interval) && !availability.metBy(interval) &&
      !availability.precededBy(interval)

  /**
   * Verifies weather the interval passed as argument is viable for each of the jury's element.
   *
   * @param jury     the viva jury
   * @param interval the interval to check for
   * @return true if the interval is viable otherwise false
   */
  private def intervalIsPossible(jury: VivaJury, interval: TimeInterval): Boolean =
    jury.advisor.availabilities.count(a => supportsInterval(a, interval)) > 0 &&
      jury.president.availabilities.count(a => supportsInterval(a, interval)) > 0 &&
      jury.coAdvisors.foldLeft(List[Boolean]())((acc, r) => 
        (r.availabilities.count(a => supportsInterval(a, interval)) > 0) :: acc).count(b => false) == 0 &&
      jury.supervisors.foldLeft(List[Boolean]())((acc, r) => 
        (r.availabilities.count(a => supportsInterval(a, interval)) > 0) :: acc).count(b => false) == 0

  /**
   * Factory method to create 'ScheduleViva' instances
   *
   * @param title the viva title
   * @param student the viva student
   * @param jury the viva jury
   * @param interval the time interval allocated to the viva
   * @return DomainError when domain rules are violated otherwise an instance
   */
  def from(title: Result[VivaTitle], student: Result[VivaStudent], jury: Result[VivaJury], 
           interval: Result[TimeInterval]): Result[ScheduleViva] =
    
    for {
      title <- title
      student <- student
      jury <- jury
      interval <- interval
      viva <- if (intervalIsPossible(jury, interval)) 
        Right(ScheduleViva(title, student, jury, interval)) 
      else Left(InvalidScheduleViva(???))
    } yield viva