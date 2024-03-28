package pj.utils

import pj.domain.resource.Availability
import pj.domain.simpleTypes.SimpleTypes.AvailabilityDateTime

object IntervalAlgebraUtils:
  def precedes(a: Availability, b: Availability): Boolean = a.end.isBefore(b.start)

  def meets(a: Availability, b: Availability): Boolean = a.end.isEqual(b.start)


