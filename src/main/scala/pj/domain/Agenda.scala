package pj.domain

import pj.domain.SimpleTypes.AgendaDuration
import pj.domain.DomainError.*
import pj.domain.services.ListService.*

// todo: terceiro argumento não é preciso?
final case class Agenda private(duration: AgendaDuration,
                                vivas: List[Viva],
                                resources: List[Resource])

object Agenda:
  def from(duration: AgendaDuration, vivas: List[Viva], resources: List[Resource]): Result[Agenda] =
    if(vivas.isEmpty) Left(InvalidVivasList("Vivas list is empty"))
    else if(hasDuplicatedValue(vivas, _.student)) Left(InvalidVivasList("Vivas list has duplicated students ids"))
    else if(hasDuplicatedValue(vivas, _.title)) Left(InvalidVivasList("Vivas list has duplicated titles"))
    else if(resources.isEmpty) Left(InvalidResourcesList("Resources list is empty"))
    else if(hasDuplicatedValue(resources, _.rId)) Left(InvalidResourcesList("Resources list has duplicated ids"))
    else if(hasDuplicatedValue(resources, _.rName)) Left(InvalidVivasList("Resources list has duplicated names"))
    else Right(Agenda(duration, vivas, resources))