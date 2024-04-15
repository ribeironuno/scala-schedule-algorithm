package pj.domain

import pj.domain.DomainError.*
import pj.domain.Result

import java.time.{LocalDateTime, LocalTime}
import java.time.format.DateTimeParseException
import scala.annotation.targetName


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

  opaque type IntervalDateTime = LocalDateTime

  object IntervalDateTime:
    def from(domainError: String => DomainError)(aDateTimeStr: String): Result[IntervalDateTime] =
      try
        Right(LocalDateTime.parse(aDateTimeStr))
      catch
        case e: DateTimeParseException => Left(domainError(aDateTimeStr))

    extension (aDateTime: IntervalDateTime)
      def to: LocalDateTime = aDateTime
      def isBefore(a: IntervalDateTime): Boolean = aDateTime.isBefore(a)
      def isEqual(a: IntervalDateTime): Boolean = aDateTime.isEqual(a)
      def isAfter(a: IntervalDateTime): Boolean = aDateTime.isAfter(a)

  opaque type AvailabilityAgendaPreference = Int

  object AvailabilityAgendaPreference:
    def from(domainError: String => DomainError)(aPreferenceStr: String): Result[AvailabilityAgendaPreference] =
      try
        val preferenceInt = aPreferenceStr.toInt
        if (preferenceInt < 1 || preferenceInt > 5) Left(domainError(s"$aPreferenceStr")) else Right(preferenceInt)
      catch
        case e: NumberFormatException => Left(domainError(s"$aPreferenceStr"))

    extension (A: AvailabilityAgendaPreference)
      @targetName("AvailabilityPreferencePlus")
      def +(a: AvailabilityAgendaPreference): SchedulePreference = a + A

  opaque type VivaTitle = String

  object VivaTitle:
    def from(vTile: String): Result[VivaTitle] =
      if (vTile.isBlank) Left(InvalidResourceName(vTile)) else Right(vTile)

  opaque type VivaStudent = String

  object VivaStudent:
    def from(vStudent: String): Result[VivaStudent] =
      if (vStudent.isBlank) Left(InvalidVivaStudent(vStudent)) else Right(vStudent)

  opaque type SchedulePreference = Int

  object SchedulePreference:
    def zero: SchedulePreference = 0

    extension (S: SchedulePreference)
      @targetName("SchedulePreferencePlus")
      def +(s: AvailabilityAgendaPreference | SchedulePreference): SchedulePreference = s + S

  opaque type AgendaDuration = LocalTime

  object AgendaDuration:
    def from(aDuration: String): Result[AgendaDuration] =
      try
        Right(LocalTime.parse(aDuration))
      catch
        case e: DateTimeParseException => Left(InvalidAgendaDuration(aDuration))