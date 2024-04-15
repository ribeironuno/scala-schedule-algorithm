package pj.domain.services

object ListService:
  def hasDuplicates[T](l: List[T]): Boolean =
    l.toSet.size != l.size



