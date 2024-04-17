package pj.domain.schedule

import pj.domain.SimpleTypes.{ResourceId, SchedulePreference, VivaDuration}

import scala.xml.Elem
import pj.domain.{AvailabilityAgenda, DomainError, Result, ScheduleViva, Viva, VivaJury, Schedule as ScheduleDomain}
import pj.domain.xml.{XMLToDomain, DomainToXML}
import pj.domain.services.ScheduleService.*
import pj.io.FileIO
import pj.domain.services.ListService.sortList

import scala.annotation.tailrec


object ScheduleMS01 extends Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation
  def create(xml: Elem): Result[Elem] =
    val agenda = XMLToDomain.parseToDomain(xml)
    val writer = DomainToXML.scheduleToXml("../../../files/schedule.xsd")
    val errorWriter = DomainToXML.errorToXml("../../../files/scheduleError.xsd")
    val outputFile = "../../../files/test/ms01/"

    agenda match
      case Right(a) =>
        val hm = initMap(a.vivas)
        val result = iterateVivas(a.duration, a.vivas, (List(), SchedulePreference.zero, hm, List()))

        result._4.headOption match
          case Some(e) =>
            FileIO.save(outputFile, errorWriter(e))
            Left(e)
          case _ =>
            ScheduleDomain.from(result._1, result._2) match
              case Right(sd) =>
                FileIO.save(outputFile, writer(sd))
                Right(writer(sd))
              case Left(e) =>
                FileIO.save(outputFile, errorWriter(e))
                Left(e)

      case Left(e) =>
        FileIO.save(outputFile, errorWriter(e))
        Left(e)

  @tailrec
  private def iterateVivas(d: VivaDuration, l: List[Viva], acc: (List[ScheduleViva], SchedulePreference, Map[ResourceId, List[AvailabilityAgenda]], List[DomainError])):
  (List[ScheduleViva], SchedulePreference, Map[ResourceId, List[AvailabilityAgenda]], List[DomainError]) =

    l match
      case h :: Nil =>
        scheduleViva(buildAvailabilitiesList(h.jury, acc._3), d) match
          case Right(as) =>
            ScheduleViva.from(h, as) match
              case Right(sv) => (sv +: acc._1, acc._2 + as.preference, rebuildAvailabilitiesMap(as, acc._3, d), acc._4)
              case Left(e) => (acc._1, acc._2, acc._3, e :: Nil)
          case Left(e) => (acc._1, acc._2, acc._3, e :: Nil)
      case h :: t =>
        scheduleViva(buildAvailabilitiesList(h.jury, acc._3), d) match
          case Right(as) =>
            ScheduleViva.from(h, as) match
              case Right(sv) => iterateVivas(d, t, (sv +: acc._1, acc._2 + as.preference, rebuildAvailabilitiesMap(as, acc._3, d), acc._4))
              case Left(e) => (acc._1, acc._2, acc._3, e :: Nil)
          case Left(e) => (acc._1, acc._2, acc._3, e :: Nil)
      case _ => acc

  private def initMap(vivas: List[Viva]): Map[ResourceId, List[AvailabilityAgenda]] =
    vivas.foldLeft(Map[ResourceId, List[AvailabilityAgenda]]())((acc, e) => {
      acc + (e.jury.advisor.rId -> sortList(e.jury.advisor.availabilities))
        + (e.jury.president.rId -> sortList(e.jury.president.availabilities))
        ++ e.jury.coAdvisors.map(r => r.rId -> sortList(r.availabilities))
        ++ e.jury.supervisors.map(r => r.rId -> sortList(r.availabilities))
    })

  private def buildAvailabilitiesList(jury: VivaJury, hm: Map[ResourceId, List[AvailabilityAgenda]]): List[List[AvailabilityAgenda]] =
    List(hm.get(jury.president.rId).fold(List())(l => l), hm.get(jury.advisor.rId).fold(List())(l => l)) :::
      jury.supervisors.map(r => hm.get(r.rId).fold(List())(l => l)) ::: jury.coAdvisors.map(r => hm.get(r.rId).fold(List())(a => a))

