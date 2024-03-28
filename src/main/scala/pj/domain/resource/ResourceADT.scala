package pj.domain.resource

import pj.domain.simpleTypes.SimpleTypes.*

sealed trait Resource(rId: ResourceId, rName: ResourceName, availabilities: List[Availability])
final case class Teacher(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource(rId, rName, availabilities: List[Availability])
final case class External(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource(rId, rName, availabilities: List[Availability])


