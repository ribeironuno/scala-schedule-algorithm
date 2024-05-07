package pj.properties

import org.scalacheck.{Properties, Test}

class ScheduleServiceProperty extends Properties("ScheduleService"):

  override def overrideParameters(prms: Test.Parameters): Test.Parameters =
    prms.withMinSuccessfulTests(100)

