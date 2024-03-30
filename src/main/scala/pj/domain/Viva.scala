package pj.domain

import pj.domain.simpleTypes.SimpleTypes.{VivaStudent, VivaTitle}

final case class Viva private(title: VivaTitle, student: VivaStudent, jury: VivaJury)

object Viva:

  def from(title: Result[VivaTitle], student: Result[VivaStudent], jury: Result[VivaJury]): Result[Viva] =
    for {
      title <- title
      student <- student
      jury <- jury
    } yield Viva(title, student, jury)
