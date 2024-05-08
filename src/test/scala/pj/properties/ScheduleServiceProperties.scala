package pj.properties

import org.scalacheck.Prop.forAll
import org.scalacheck.{Properties, Test}
import pj.properties.Generators.*

class ScheduleServiceProperties extends Properties("ScheduleService"):

  val MIN_SUCCESSFUL_TESTS = 10
  val NUMBER_OF_RESOURCES_TO_GENERATE = 20
  val NUMBER_OF_VIVA_TITLES_TO_GENERATE = 20
  val NUMBER_OF_VIVA_STUDENTS_TO_GENERATE = 20

  override def overrideParameters(prms: Test.Parameters): Test.Parameters =
    prms.withMinSuccessfulTests(MIN_SUCCESSFUL_TESTS)

  // Resources ---------------------------------------------------------------------------------------------------------

  property("ResourceID must be valid (Teachers)") =
    forAll(genResourceId(true)) { rid =>
      "^T\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceIDs must be unique (Teachers)") =
    forAll(genResourceIds(true, NUMBER_OF_RESOURCES_TO_GENERATE)) { rids =>
      rids.sizeIs == NUMBER_OF_RESOURCES_TO_GENERATE
    }

  property("ResourceID must be valid (Externals)") =
    forAll(genResourceId(false)) { rid =>
      "^E\\d{3}$".r.matches(rid.toString)
    }

  property("ResourceIDs must be unique (Externals)") =
    forAll(genResourceIds(false, NUMBER_OF_RESOURCES_TO_GENERATE)) { rids =>
      rids.sizeIs == NUMBER_OF_RESOURCES_TO_GENERATE
    }

  property("ResourceName must be valid") =
    forAll(genResourceName) { rname =>
      rname.toString.length >= RESOURCE_NAME_LENGTH_MIN && rname.toString.length <= RESOURCE_NAME_LENGTH_MAX
    }

  // AvailabilityAgendaPreference --------------------------------------------------------------------------------------

  property("AvailabilityAgendaPreference must be valid") =
    forAll(getAvailabilityAgendaPreference) { aap =>
      aap.toString.toInt >= AVAILABILITY_AGENDA_PREFERENCE_MIN && aap.toString.toInt <= AVAILABILITY_AGENDA_PREFERENCE_MAX
    }

  // VivaTitle ---------------------------------------------------------------------------------------------------------

  property("VivaTitle must be valid") =
    forAll(genVivaTitle) { title =>
      title.toString.length >= VIVA_TITLE_LENGTH_MIN && title.toString.length <= VIVA_TITLE_LENGTH_MAX
    }

  property("VivaTitles must be unique") =
    forAll(genVivaTitles(NUMBER_OF_VIVA_TITLES_TO_GENERATE)) { titles =>
      titles.sizeIs == NUMBER_OF_VIVA_TITLES_TO_GENERATE
    }

  // VivaStudent -------------------------------------------------------------------------------------------------------

  property("VivaStudent must be valid") =
    forAll(genVivaStudent) { student =>
      student.toString.length >= VIVA_STUDENT_LENGTH_MIN && student.toString.length <= VIVA_STUDENT_LENGTH_MAX
    }

  property("VivaStudents must be unique") =
    forAll(genVivaStudents(NUMBER_OF_VIVA_STUDENTS_TO_GENERATE)) { students =>
      students.sizeIs == NUMBER_OF_VIVA_STUDENTS_TO_GENERATE
    }

  // VivaDuration ------------------------------------------------------------------------------------------------------

  property("VivaDuration must be valid") =
    forAll(genDuration) { duration =>
      "^\\d{2}:\\d{2}:\\d{2}$".r.matches(duration.toString)
    }

  property("VivaDuration with ceiling must be less than or equal to VivaDuration") =
    forAll(genDuration) { duration =>
      forAll(genDurationWithCeiling(duration)) { durationWithCeiling =>
        duration.toSeconds >= durationWithCeiling.toSeconds
      }
    }

  // IntervalTime ------------------------------------------------------------------------------------------------------
