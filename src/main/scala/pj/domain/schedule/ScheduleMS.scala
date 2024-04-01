package pj.domain.schedule

import pj.domain.Result
import scala.xml.Elem

trait ScheduleMS:
  def create(xml: Elem): Result[Elem]
