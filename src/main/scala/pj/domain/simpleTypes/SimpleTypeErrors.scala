package pj.domain.simpleTypes

/**
 * Not sure if this enum should be merged into the DomainError file
 */
enum SimpleTypeErrors:
  case InvalidResourceId(rId: String, error: String)
  case InvalidResourceName(rName: String, error: String)
  case InvalidAvailabilityPreference(aPreference: Int, error: String)
  case InvalidVivaTitle(vTitle: String, error: String)
  case InvalidVivaStudent(vStudent: String, error: String)