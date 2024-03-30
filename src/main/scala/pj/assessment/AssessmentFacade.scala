   package pj.assessment

import scala.xml.Elem
import pj.domain.Result
import pj.domain.schedule.{ScheduleMS, ScheduleMS01, ScheduleMS03}

object AssessmentMS01 extends ScheduleMS:
  def create(xml: Elem): Result[Elem] = ScheduleMS01.create(xml)

object AssessmentMS03 extends ScheduleMS:
  def create(xml: Elem): Result[Elem] = ScheduleMS03.create(xml)
