package pj.domain.services

object ListService:
  def hasDuplicates[T](l: List[T]): Boolean =
    l.toSet.size != l.size

  def hasDuplicatedValue[T](list: List[T], selector: T => Any): Boolean =
    list.distinctBy(selector).size != list.size



