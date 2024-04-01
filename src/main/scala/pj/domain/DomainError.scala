package pj.domain


type Result[A] = Either[DomainError, A]

enum DomainError:
  case IOFileProblem(error: String)
  case XMLError(error: String)
  case InvalidAvailability(error: String)
  case InvalidResourceId(error: String)
  case InvalidResourceName(error: String)
  case InvalidAvailabilityPreference(error: String)
  case InvalidVivaTitle(error: String)
  case InvalidVivaStudent(error: String)
  case InvalidVivaJuryConstitution(error: String)
  case InvalidScheduleViva(error: String)