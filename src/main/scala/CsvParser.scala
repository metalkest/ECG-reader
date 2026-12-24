package fs

/** Parses CSV lines into measurements, warnings, and an optional header. */
object CsvParser {
  /**
    * Purely parses data rows without performing filesystem I/O.
    *
    * Warning line numbers use an `offset` of 2 when a header is extracted and
    * 1 otherwise.
    *
    * @param rawlines
    *   input lines to parse
    * @return
    *   `(measurements, errors, header)` in that order
    */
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

  /**
    * Extracts the first line as a `header` when it is nonblank and all
    * comma-separated fields are non-numeric.
    *
    * A blank first line is retained as data. Because detection is heuristic,
    * a non-numeric invalid first data row may instead be treated as a header.
    *
    * @param lines
    *   input lines
    * @return
    *   the remaining lines and an optional extracted `header`
    */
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
