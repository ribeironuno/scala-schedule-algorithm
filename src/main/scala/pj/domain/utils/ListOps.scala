package pj.utils

import pj.domain.Result

object ListOps:
  def turnIntoResultList[A](results: List[Result[A]]): Result[List[A]] =
    results.foldRight[Result[List[A]]](Right(List())):
      (result, acc) => for {result <- result; acc <- acc} yield result :: acc
