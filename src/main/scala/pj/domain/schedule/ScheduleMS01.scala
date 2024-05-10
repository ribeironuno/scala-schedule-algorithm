package pj.domain.schedule

import pj.domain.SimpleTypes.{ResourceId, SchedulePreference, VivaDuration}

import scala.xml.Elem
import pj.domain.{Agenda, AvailabilityAgenda, DomainError, Result, ScheduleViva, Viva, VivaJury, Schedule as ScheduleDomain}
import pj.domain.xml.{DomainToXML, XMLToDomain}
import pj.domain.services.ScheduleService.*
import pj.domain.services.ListService.sortList

import scala.annotation.tailrec


object ScheduleMS01 extends Schedule:

  /**
   * Algorithm entry point
   *
   * @param xml the xml root element
   * @return the result xml element of the algorithm
   */
  def create(xml: Elem): Result[Elem] =
    val agenda = XMLToDomain.parseToDomain(xml)
    val writer = DomainToXML.scheduleToXml("../../schedule.xsd")

    agenda match
      case Right(a) => execScheduleMS01(a) match
        case Right(sd) => Right(writer(sd)) // algorithm output if everything went fine
        case Left(e) => Left(e)
      case Left(e) => Left(e)

  def execScheduleMS01(agenda: Agenda): Result[ScheduleDomain] =
    val hm = initMap(agenda.vivas)
    val result = iterateVivas(agenda.duration, agenda.vivas, (List(), SchedulePreference.zero, hm, None))

    // verify the presence of a domain error during iterateVivas() call
    result._4 match
      case Some(e) => Left(e) // some domain error was found during iterateVivas()
      case _ => ScheduleDomain.from(result._1.sortBy(sv => sv.aSchedule), result._2)

  /**
   * Iterates the vivas in a recursive way and carries data along the recursive calls
   *
   * @param d   duration of the vivas
   * @param l   list of vivas to iterate
   * @param acc the data that has to be carried during the iterations. The 4-tuple carries respectively:
   *            - list of scheduled vivas
   *            - schedule preference
   *            - map that holds the updated resource's availabilities considering the already scheduled vivas
   *            - Serves as an indicator that during the iteration a domain error was created
   * @return the carried data along the recursive calls
   */
  @tailrec
  private def iterateVivas(d: VivaDuration, l: List[Viva], acc: (List[ScheduleViva], SchedulePreference, Map[ResourceId, List[AvailabilityAgenda]], Option[DomainError])):
  (List[ScheduleViva], SchedulePreference, Map[ResourceId, List[AvailabilityAgenda]], Option[DomainError]) =

    l match
      case h :: Nil =>
        scheduleViva(buildAvailabilitiesList(h.jury, acc._3), d) match
          case Right(as) => // is possible to schedule the viva
            (ScheduleViva(h, as) +: acc._1, acc._2 + as.preference, rebuildAvailabilitiesMap(as, h.jury, acc._3, d), acc._4)
          case Left(e) => (acc._1, acc._2, acc._3, Some(e)) // is not possible to schedule the viva
      case h :: t =>
        scheduleViva(buildAvailabilitiesList(h.jury, acc._3), d) match
          case Right(as) => // is possible to schedule the viva
            iterateVivas(d, t, (ScheduleViva(h, as) +: acc._1, acc._2 + as.preference, rebuildAvailabilitiesMap(as, h.jury, acc._3, d), acc._4))
          case Left(e) => (acc._1, acc._2, acc._3, Some(e)) // is not possible to schedule the viva
      case _ => acc

  /**
   * Initializes the map that will hold the updated resource's availabilities considering the already scheduled vivas
   *
   * @param vivas the vivas
   * @return the map
   */
  private def initMap(vivas: List[Viva]): Map[ResourceId, List[AvailabilityAgenda]] =
    vivas.foldLeft(Map[ResourceId, List[AvailabilityAgenda]]())((acc, e) => {
      acc + (e.jury.advisor.rId -> sortList(e.jury.advisor.availabilities))
        + (e.jury.president.rId -> sortList(e.jury.president.availabilities))
        ++ e.jury.coAdvisors.map(r => r.rId -> sortList(r.availabilities))
        ++ e.jury.supervisors.map(r => r.rId -> sortList(r.availabilities))
    })

  /**
   * Puts all the resources availabilities lists into a list 
   *
   * @param jury the viva jury (resources)
   * @param hm   the resources updated availabilities
   * @return the list of availabilities lists
   */
  private def buildAvailabilitiesList(jury: VivaJury, hm: Map[ResourceId, List[AvailabilityAgenda]]): List[List[AvailabilityAgenda]] =
    List(hm.get(jury.president.rId).fold(List())(l => l), hm.get(jury.advisor.rId).fold(List())(l => l)) :::
      jury.supervisors.map(r => hm.get(r.rId).fold(List())(l => l)) ::: jury.coAdvisors.map(r => hm.get(r.rId).fold(List())(a => a))