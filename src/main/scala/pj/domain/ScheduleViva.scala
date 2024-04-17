package pj.domain

import pj.domain.DomainError.InvalidScheduleViva
import pj.domain.Result
import pj.domain.services.VivaService.*

final case class ScheduleViva private(viva: Viva, 
                                      aSchedule: AvailabilitySchedule)

object ScheduleViva:
  /**
   * Factory method to create 'ScheduleViva' instances
   *
   * @param viva     the viva information that contains: title, student, and jury
   * @param interval the interval allocated to this viva, that contains the start and end time
   * @return DomainError when domain rules are violated otherwise an instance
   */
  def from(viva: Viva, as: AvailabilitySchedule): Result[ScheduleViva] =
    Right(ScheduleViva(viva, as))
//todo : verificações redundantes ?
//    if (intervalIsPossible(viva.jury, interval))
//      for {
//        preference <- getScheduleVivaTotalPreference(viva.jury, interval)
//      } yield ScheduleViva(viva, AvailabilitySchedule(interval, preference))
//    else
//      Left(InvalidScheduleViva(???))