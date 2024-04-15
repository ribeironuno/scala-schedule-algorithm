package pj.domain

import pj.domain.Result
import pj.domain.SimpleTypes.AgendaDuration

import java.time.LocalTime

// todo: put private
final case class Agenda(duration: AgendaDuration,
                                vivas: List[Viva],
                                resources: List[Resource])

object Agenda:

  def from(duration: AgendaDuration, vivas: List[Viva], resources: List[Resource]): Result[Agenda] = ???