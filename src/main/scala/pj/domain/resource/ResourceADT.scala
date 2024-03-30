package pj.domain.resource

import pj.domain.DomainError.InvalidAvailability
import pj.domain.simpleTypes.SimpleTypes.*
import pj.domain.{DomainError, Result}

import scala.util.Right

sealed trait Resource:
  val rId: ResourceId
  val rName: ResourceName
  val availabilities: List[Availability]

  override def equals(obj: Any): Boolean = obj match
    case other: Resource => this.rId.isEqual(other.rId)
    case _ => false

final case class Teacher private(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource

final case class External private(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource

object Teacher:
  def from(rId: Result[ResourceId], rName: Result[ResourceName], availabilities: List[Result[Availability]]): Result[Teacher] =
    for {
      rId <- rId
      rName <- rName
      availabilities <- availabilities.foldRight(Right(Nil): Either[DomainError, List[Availability]]):
        (e, acc) => for (xs <- acc; x <- e) yield x :: xs
      teacher <-
        if (availabilities.sizeIs == 1 || availabilities.sortWith((c, n) => c.start.isBefore(n.end))
          .zip(availabilities.drop(1)).count((c, n) => !c.precedes(n) && !c.meets(n)) == 0)
          Right(Teacher(rId, rName, availabilities))
        else Left(InvalidAvailability(s"invalid availabilities for resource $rId"))
    } yield teacher


object External:
  def from(rId: Result[ResourceId], rName: Result[ResourceName], availabilities: List[Result[Availability]]): Result[External] =
    for {
      rId <- rId
      rName <- rName
      availabilities <- availabilities.foldRight(Right(Nil): Either[DomainError, List[Availability]]):
        (e, acc) => for (xs <- acc; x <- e) yield x :: xs
      external <-
        if (availabilities.sizeIs == 1 || availabilities.sortWith((c, n) => c.start.isBefore(n.end))
          .zip(availabilities.drop(1)).count((c, n) => !c.precedes(n) && !c.meets(n)) == 0)
          Right(External(rId, rName, availabilities))
        else Left(InvalidAvailability(s"invalid availabilities for resource $rId"))
    } yield external