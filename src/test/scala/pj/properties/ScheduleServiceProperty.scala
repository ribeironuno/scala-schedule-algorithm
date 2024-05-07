package pj.properties

import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Prop, Properties}
import pj.domain.DomainError.InvalidTimeInterval
import pj.domain.{Result, TimeInterval}
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, IntervalDateTime, ResourceId, VivaDuration, VivaStudent}

import java.time.{LocalDateTime, ZoneOffset}
import scala.concurrent.duration.Duration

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

  // generates a TimeInterval of a random valid start date that has the duration passed
  def genGlobalIntervalTime(duration: VivaDuration): Gen[TimeInterval] =
    for {
      start <- Gen.choose(LocalDateTime.MIN.toEpochSecond(ZoneOffset.UTC),
        LocalDateTime.MAX.toEpochSecond(ZoneOffset.UTC) - duration.toSeconds)
      end <- Gen.choose(start + duration.toSeconds, LocalDateTime.MAX.toEpochSecond(ZoneOffset.UTC))

      idtStart <- extractGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start))
      idtEnd <- extractGen(IntervalDateTime.from(InvalidTimeInterval.apply)(end))

      interval <- extractGen(TimeInterval.from(idtStart, idtEnd))
    } yield interval

  // given a period of time and a duration, generates a random period of time within it
  def genVivaIntervalTimeOf(globalTimeInterval: TimeInterval, vivaDuration: VivaDuration): Gen[TimeInterval] =
    for {
      start <- Gen.chooseNum(globalTimeInterval.start.toSeconds, globalTimeInterval.end.toSeconds - vivaDuration.toSeconds)

      idtStart <- extractGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start))
      idtEnd <- extractGen(IntervalDateTime.from(InvalidTimeInterval.apply)(start + vivaDuration.toSeconds))

      interval <- extractGen(TimeInterval.from(idtStart, idtEnd))
    } yield interval