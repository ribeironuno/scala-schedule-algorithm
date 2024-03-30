package pj.domain

import pj.domain.DomainError.*
import pj.domain.Result

import java.time.LocalDateTime


object SimpleTypes:
  opaque type ResourceId = String

  object ResourceId:
    def from(rId: String): Result[ResourceId] =
      if (rId.isBlank || !rId.matches("[TE][0-9]{3}")) Left(InvalidResourceId(rId)) else Right(rId)

    extension (rId: ResourceId)
      def isEqual(r: ResourceId): Boolean = r.equals(rId)

  opaque type ResourceName = String

  object ResourceName:
    def from(rName: String): Result[ResourceName] =
      if (rName.isBlank) Left(InvalidResourceName(rName)) else Right(rName)

    extension (rName: ResourceName)
      def isEqual(rn: ResourceName): Boolean = rn.equals(rName)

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
      if (aPreference < 1 || aPreference > 5) Left(InvalidAvailabilityPreference(s"$aPreference")) else Right(aPreference)

  opaque type VivaTitle = String

  object VivaTitle:
    def from(vTile: String): Result[VivaTitle] =
      if (vTile.isBlank) Left(InvalidResourceName(vTile)) else Right(vTile)

  opaque type VivaStudent = String

  object VivaStudent:
    def from(vStudent: String): Result[VivaStudent] =
      if (vStudent.isBlank) Left(InvalidVivaStudent(vStudent)) else Right(vStudent)