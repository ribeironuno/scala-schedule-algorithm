package pj.properties

import org.scalacheck.Prop.forAll
import org.scalacheck.{Properties, Test}
import pj.domain.SimpleTypes.VivaDuration
import pj.properties.Generators.{RESOURCE_NAME_LENGTH_MAX, RESOURCE_NAME_LENGTH_MIN, genDuration, genDurationWithCeiling, genResourceId}

class ScheduleServiceProperties extends Properties("ScheduleService"):

  override def overrideParameters(prms: Test.Parameters): Test.Parameters =
    prms.withMinSuccessfulTests(100)

  property("ResourceID must be valid (Teachers)") =
    forAll(genResourceId(true, List())) { rid =>
      "^T\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceID must be valid (Externals)") =
    forAll(genResourceId(false, List())) { rid =>
      "^E\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceName must be valid") =
    forAll(Generators.genResourceName) { rname =>
      rname.toString.length >= RESOURCE_NAME_LENGTH_MIN && rname.toString.length <= RESOURCE_NAME_LENGTH_MAX
    }

  property("VivaDuration with ceiling must be less than or equal to VivaDuration") =
    forAll(genDuration) { duration =>
      forAll(genDurationWithCeiling(duration)) { durationWithCeiling =>
        duration.toSeconds >= durationWithCeiling.toSeconds
      }
    }