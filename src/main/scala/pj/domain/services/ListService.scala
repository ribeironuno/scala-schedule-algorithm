package pj.domain.services

object ListService:
  def hasDuplicates[T](l: List[T]): Boolean =
    l.toSet.sizeIs != l.sizeIs



