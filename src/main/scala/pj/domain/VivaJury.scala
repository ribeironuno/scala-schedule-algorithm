package pj.domain

import pj.domain.DomainError.InvalidVivaJuryConstitution
import pj.domain.resource.{External, Resource, Teacher}
import pj.utils.ListOps

/**
 * The viva jury is a a set of resources (teacher or external persons), each of which has a role in the viva.
 * The roles associated with the viva are:
 *   - one jury President (mandatory) - it can be a teacher
 *   - one Advisor (mandatory) - it can be a teacher
 *   - zero or more Co-advisors (optional) - it can be a teacher or external
 *   - zero or more Supervisors (optional) - it can be a external
 *
 * Note: Each teacher, external person can have only one role.
 */
final case class VivaJury private(president: Teacher, advisor: Teacher, coAdvisors: List[Resource], supervisors: List[External])

object VivaJury:

  private def hasDuplicateResources(president: Teacher, advisor: Teacher, coAdvisors: List[Resource], supervisors: List[External]): Boolean =
    val merge: List[Resource] = president :: advisor :: coAdvisors ::: supervisors
    merge.toSet.size != merge.size

  def from(president: Result[Teacher], advisor: Result[Teacher], coAdvisors: List[Result[Resource]], supervisors: List[Result[External]]): Result[VivaJury] =
    for {
      president <- president
      advisor <- advisor
      coAdvisors <- ListOps.turnIntoResultList(coAdvisors)
      supervisors <- ListOps.turnIntoResultList(supervisors)
      result <- if (hasDuplicateResources(president, advisor, coAdvisors, supervisors))
        Left(InvalidVivaJuryConstitution("there is duplication of resources in the viva jury"))
      else Right(VivaJury(president, advisor, coAdvisors, supervisors))
    } yield result
