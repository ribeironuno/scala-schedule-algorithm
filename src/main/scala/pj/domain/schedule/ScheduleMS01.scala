package pj.domain.schedule

import pj.domain.SimpleTypes.{ResourceId, SchedulePreference}

import scala.xml.Elem
import pj.domain.{AvailabilityAgenda, DomainError, Result, ScheduleViva, Schedule as ScheduleDomain}
import pj.domain.xml.XMLParser
import pj.domain.services.ScheduleService.*


object ScheduleMS01 extends Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation
  def create(xml: Elem): Result[Elem] =
    val agenda = XMLParser.parseToDomain(xml)

    agenda match
      case Right(a) =>

        // meter todas as availabilitites dentro do hashmap
        val hm = Map[ResourceId, List[AvailabilityAgenda]]()

        val result = a.vivas.foldLeft((List[ScheduleViva](), SchedulePreference.zero, hm))((acc, e) => {
          // funcao que recolhe as availabilities de todos os elementos do jury

          scheduleViva(???, a.duration) match
            case Right(as) =>
              ScheduleViva.from(e, as) match
                case Right(sv) => (sv +: acc._1, acc._2 + as.preference, rebuildAvailabilitiesMap(as, hm))
                case Left(e) => ???
            case Left(e) => ???
        })

        ScheduleDomain.from(result._1, result._2) match
          case Right(sd) => ???
          case Left(e) => ???

      case Left(e) => ???

    // REMOVER ESTA LINHA DEPOIS
    Right(xml)