package pj.domain

import org.scalatest.funsuite.AnyFunSuite
import pj.domain.DomainError.InvalidPreference
import pj.domain.SimpleTypes.{AvailabilityAgendaPreference, SchedulePreference}

class SchedulePreferenceTest extends AnyFunSuite:

  test("SchedulePreference zero value"):
      assert(SchedulePreference.zero.equals(0))

  test("SchedulePreference addition with SchedulePreference"):
    val sp1: SchedulePreference = SchedulePreference.zero
    val sp2: SchedulePreference = SchedulePreference.zero
    assert((sp1 + sp2).equals(0))

  test("SchedulePreference addition with AvailabilityAgendaPreference"):
    val sp = SchedulePreference.zero
    val aap = AvailabilityAgendaPreference.from(InvalidPreference.apply)("5")
    aap match
      case Right(x) =>
        assert((sp + x).equals(5))
      case _ => Left(InvalidPreference)




