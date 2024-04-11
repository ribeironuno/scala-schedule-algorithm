package pj.domain.services

import pj.domain.Interval

object IntervalService:

  def precedes(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start)

  def meets(a: Interval, b: Interval): Boolean = a.end.isEqual(b.start)

  def overlaps(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isBefore(b.start)

  def finishedBy(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isEqual(b.end)

  def contains(a: Interval, b: Interval): Boolean = a.start.isBefore(b.start) && a.end.isAfter(b.end)

  def starts(a: Interval, b: Interval): Boolean = a.start.isEqual(b.start) && a.end.isBefore(b.end)

  def equals(a: Interval, b: Interval): Boolean = a.start.isEqual(b.start) && a.end.isEqual(b.end)

  //converse
  def startedBy(a: Interval, b: Interval): Boolean = starts(b, a)

  def during(a: Interval, b: Interval): Boolean = contains(b, a)

  def finishes(a: Interval, b: Interval): Boolean = finishedBy(b, a)

  def overlappedBy(a: Interval, b: Interval): Boolean = overlaps(b, a)

  def metBy(a: Interval, b: Interval): Boolean = meets(b, a)

  def precededBy(a: Interval, b: Interval): Boolean = precedes(b, a)


