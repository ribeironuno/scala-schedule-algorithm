package pj.domain

import pj.domain.SimpleTypes.*

final case class AgendaViva private(title: VivaTitle, student: VivaStudent, jury: VivaJury)

object AgendaViva:
  def from(title: Result[VivaTitle], student: Result[VivaStudent], jury: Result[VivaJury]): Result[AgendaViva] =
    for {
      title <- title
      student <- student
      jury <- jury
    } yield AgendaViva(title, student, jury)
