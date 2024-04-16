package pj.domain.services

import scala.Ordered
import math.Ordered.orderingToOrdered

object ListService:
  def hasDuplicates[T](l: List[T]): Boolean =
    l.toSet.size != l.size

  def hasDuplicatedValue[T](list: List[T], selector: T => Any): Boolean =
    list.distinctBy(selector).size != list.size

  def orderList[T: Ordering](l: List[T]): List[T] =
    l.sortWith((s, t) => s.compare(t) < 0)




