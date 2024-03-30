package pj.domain

import pj.domain.SimpleTypes.*

final case class Viva private(title: VivaTitle, student: VivaStudent, jury: VivaJury)

object Viva:

  def from(title: Result[VivaTitle], student: Result[VivaStudent], jury: Result[VivaJury]): Result[Viva] =
    for {
      title <- title
      student <- student
      jury <- jury
    } yield Viva(title, student, jury)
