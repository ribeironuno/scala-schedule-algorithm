package pj

import pj.domain.DomainError.XMLError

import scala.xml.*
import pj.io.FileIO.*
import pj.xml.XMLParser

object Main:

  def main(args: Array[String]): Unit =

    val xmlContent = load("./files/assessment/ms01/valid_agenda_01_in.xml")

    xmlContent match
      case Right(xml) =>
        val agenda = XMLParser.parseToDomain(xml.toString)
        println(agenda)
      case _ => Left(XMLError("Error getting xml"))