package pj.domain.resource

import pj.domain.DomainError.InvalidAvailability
import pj.domain.simpleTypes.SimpleTypes.*
import pj.domain.{DomainError, Result}
import pj.utils.IntervalAlgebraUtils.*

import scala.util.Right

sealed trait Resource(rId: ResourceId, rName: ResourceName, availabilities: List[Availability])

final case class Teacher(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource(rId, rName, availabilities: List[Availability])

final case class External(rId: ResourceId, rName: ResourceName, availabilities: List[Availability]) extends Resource(rId, rName, availabilities: List[Availability])

object Teacher:
  def from(rId: Result[ResourceId], rName: Result[ResourceName], availabilities: List[Result[Availability]]): Result[Teacher] =
    for {
      rId <- rId
      rName <- rName
      availabilities <- availabilities.foldRight(Right(Nil): Either[DomainError, List[Availability]]):
        (e, acc) => for (xs <- acc; x <- e) yield x :: xs
      teacher <-
        if (availabilities.sizeIs == 1 || availabilities.sortWith((c, n) => c.start.isBefore(n.end))
          .zip(availabilities.drop(1)).count((c, n) => !precedes(c, n) && !meets(c, n)) == 0)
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
          .zip(availabilities.drop(1)).count((c, n) => !precedes(c, n) && !meets(c, n)) == 0)
          Right(External(rId, rName, availabilities))
        else Left(InvalidAvailability(s"invalid availabilities for resource $rId"))
    } yield external