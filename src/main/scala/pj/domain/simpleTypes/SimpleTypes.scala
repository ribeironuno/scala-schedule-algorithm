package pj.domain.simpleTypes

import pj.domain.Result
import pj.domain.DomainError.*

import java.time.LocalDateTime


object SimpleTypes:
  opaque type ResourceId = String

  object ResourceId:
    def from(rId: String): Result[ResourceId] =
      if (rId.isBlank) Left(InvalidResourceId(???)) else Right(rId)

  opaque type ResourceName = String

  object ResourceName:
    def from(rName: String): Result[ResourceName] =
      if (rName.isBlank) Left(InvalidResourceName(???)) else Right(rName)

  /**
   * Method from has to be reviewed
   */
  opaque type AvailabilityDateTime = LocalDateTime

  object AvailabilityDateTime:
    def from(aDateTime: LocalDateTime): Result[AvailabilityDateTime] =
      Right(aDateTime)

    extension (aDateTime: AvailabilityDateTime)
      def to: LocalDateTime = aDateTime
      def isBefore(a: AvailabilityDateTime): Boolean = aDateTime.isBefore(a)
      def isEqual(a: AvailabilityDateTime): Boolean = aDateTime.isEqual(a)
      def isAfter(a: AvailabilityDateTime): Boolean = aDateTime.isAfter(a)

  opaque type AvailabilityPreference = Int

  object AvailabilityPreference:
    def from(aPreference: Int): Result[AvailabilityPreference] =
      if (aPreference < 1 || aPreference > 5) Left(InvalidAvailabilityPreference(???)) else Right(aPreference)

  opaque type VivaTitle = String

  object VivaTile:
    def from(vTile: String): Result[VivaTitle] =
      if (vTile.isBlank) Left(InvalidResourceName(???)) else Right(vTile)

  opaque type VivaStudent = String

  object VivaStudent:
    def from(vStudent: String): Result[VivaStudent] =
      if (vStudent.isBlank) Left(InvalidVivaStudent(???)) else Right(vStudent)