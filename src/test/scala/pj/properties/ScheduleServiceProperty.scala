package pj.properties

import org.scalacheck.{Gen, Properties}
import pj.domain.Result
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, ResourceId, VivaStudent}

class ScheduleServiceProperty extends Properties("ScheduleService"):

  def extractGen[T](result: Result[T]): Gen[T] =
    result.fold(e => Gen.fail, r => Gen.const(r))

  def genVivaStudent: Gen[VivaStudent] =
    for {
      chars <- Gen.listOfN(15, Gen.alphaLowerChar)
      vs <- extractGen(VivaStudent.from(chars.mkString))
    } yield vs

  def genResourceId(isTeacher: Boolean): Gen[ResourceId] =
    val prefix = if (isTeacher) "T" else "E"
    for {
      num <- Gen.chooseNum(1, 999)
      rid <- extractGen(ResourceId.from(prefix + "%03d".format(num)))
    } yield rid