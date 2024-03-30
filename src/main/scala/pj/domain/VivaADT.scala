package pj.domain

import pj.domain.SimpleTypes.*

sealed trait Viva(title: VivaTitle, student: VivaStudent, jury: VivaJury)

final case class AgendaViva(title: VivaTitle, student: VivaStudent, jury: VivaJury) extends Viva(title, student, jury)

final case class ScheduleViva(title: VivaTitle, student: VivaStudent, jury: VivaJury, start: AvailabilityDateTime, end: AvailabilityDateTime)

object AgendaViva:

  def from(title: Result[VivaTitle], student: Result[VivaStudent], jury: Result[VivaJury]): Result[AgendaViva] =
    for {
      title <- title
      student <- student
      jury <- jury
    } yield AgendaViva(title, student, jury)
