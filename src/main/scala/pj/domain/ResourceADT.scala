package pj.domain

import pj.domain.DomainError.InvalidAvailability
import pj.domain.SimpleTypes.{ResourceId, ResourceName}
import pj.utils.ListOps

import scala.util.Right

sealed trait Resource:
  val rId: ResourceId
  val rName: ResourceName
  val availabilities: List[Availability]

  override def equals(obj: Any): Boolean = obj match
    case other: Resource => this.rId.isEqual(other.rId)
    case _ => false

final case class Teacher private(override val rId: ResourceId, override val rName: ResourceName, override val availabilities: List[Availability]) extends Resource

final case class External private(override val rId: ResourceId, override val rName: ResourceName, override val availabilities: List[Availability]) extends Resource

object Teacher:
  def from(rId: Result[ResourceId], rName: Result[ResourceName], availabilities: List[Result[Availability]]): Result[Teacher] =
    for {
      rId <- rId
      rName <- rName
      availabilities <- if (availabilities.sizeIs == 0) Left(InvalidAvailability(availabilities.toString())) else ListOps.turnIntoResultList(availabilities)
      teacher <-
        if (availabilities.sizeIs == 1 || availabilities.sortWith((c, n) => c.start.isBefore(n.end))
          .zip(availabilities.drop(1)).count((c, n) => !c.precedes(n) && !c.meets(n)) == 0)
          Right(Teacher(rId, rName, availabilities))
        else Left(InvalidAvailability(availabilities.toString()))
    } yield teacher


object External:
  def from(rId: Result[ResourceId], rName: Result[ResourceName], availabilities: List[Result[Availability]]): Result[External] =
    for {
      rId <- rId
      rName <- rName
      availabilities <- if (availabilities.sizeIs == 0) Left(InvalidAvailability(availabilities.toString())) else ListOps.turnIntoResultList(availabilities)
      external <-
        if (availabilities.sizeIs == 1 || availabilities.sortWith((c, n) => c.start.isBefore(n.end))
          .zip(availabilities.drop(1)).count((c, n) => !c.precedes(n) && !c.meets(n)) == 0)
          Right(External(rId, rName, availabilities))
        else Left(InvalidAvailability(availabilities.toString()))
    } yield external