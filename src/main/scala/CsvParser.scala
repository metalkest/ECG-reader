package fs

object CsvParser {
  def parse(
      rawlines: List[String]
  ): (List[Measurements], List[String], Option[String]) = {
    val (lines, header) = extractHeader(rawlines)
    val offset = if (header.isDefined) 2 else 1
    val (errors, measurements) = lines.zipWithIndex.partitionMap {
      case (line, index) =>
        val lineNo = index + offset
        line.split(",") match {
          case Array(x, y) =>
            (x.trim.toDoubleOption, y.trim.toDoubleOption) match {
              case (Some(a), Some(b)) => Right(Measurements(a, b))
              case _ =>
                Left(
                  s"Warning: invalid number in line:$lineNo {$line} - was ignored"
                )
            }
          case _ =>
            Left(s"Warning: Wrong format in line:$lineNo {$line} - was ignored")
        }
    }
    (measurements, errors, header)
  }

  def extractHeader(lines: List[String]): (List[String], Option[String]) = {
    lines match {
      case head :: tail =>
        if (
          head.trim.nonEmpty && head
            .split(",")
            .forall(parts => parts.trim.toDoubleOption.isEmpty)
        ) {
          (tail, Some(head))
        } else {
          (lines, None)
        }
      case Nil => (Nil, None)
    }
  }

}
