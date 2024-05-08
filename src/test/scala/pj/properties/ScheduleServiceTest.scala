package pj.properties

import org.scalatest.funsuite.AnyFunSuite

class ScheduleServiceTest extends AnyFunSuite:

  test("Property-based test for ScheduleService"):
    val props = new ScheduleServiceProperties
    props.check()