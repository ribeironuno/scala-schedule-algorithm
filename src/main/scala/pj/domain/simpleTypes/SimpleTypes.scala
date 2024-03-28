package pj.domain.simpleTypes

import pj.domain.simpleTypes.SimpleTypeErrors.*

import java.time.LocalDateTime


object SimpleTypes:
  private type Result[A] = Either[SimpleTypeErrors, A]

  opaque type ResourceId = String

  object ResourceId:
    def from(rId: String): Result[ResourceId] =
      if (rId.isBlank) Left(InvalidResourceId(rId, ???)) else Right(rId)

  opaque type ResourceName = String

  object ResourceName:
    def from(rName: String): Result[ResourceName] =
      if (rName.isBlank) Left(InvalidResourceName(rName, ???)) else Right(rName)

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

  opaque type AvailabilityPreference = Int

  object AvailabilityPreference:
    def from(aPreference: Int): Result[AvailabilityPreference] =
      if (aPreference < 1 || aPreference > 5) Left(InvalidAvailabilityPreference(aPreference, ???)) else Right(aPreference)

  opaque type VivaTile = String

  object VivaTile:
    def from(vTile: String): Result[VivaTile] =
      if (vTile.isBlank) Left(InvalidResourceName(vTile, ???)) else Right(vTile)

  opaque type VivaStudent = String

  object VivaStudent:
    def from(vStudent: String): Result[VivaStudent] =
      if (vStudent.isBlank) Left(InvalidVivaStudent(vStudent, ???)) else Right(vStudent)


