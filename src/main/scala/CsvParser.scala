package fs

object CsvParser {
  def parse(lines: List[String]): (List[Measurements], List[String]) = {
    val (errors, measurements) = lines.zipWithIndex.partitionMap {
      case (line, index) =>
        val lineNo = index + 1
        line.split(",") match {
          case Array(x, y) =>
            (x.trim.toDoubleOption, y.trim.toDoubleOption) match {
              case (Some(a), Some(b)) => Right(Measurements(a, b))
              case _                  => Left(s"Warning: invalid number in line:$lineNo {$line} - was ignored")
            }
          case _ =>
            Left(s"Warning: Wrong format in line:$lineNo {$line} - was ignored")
        }
    }
    (measurements, errors)
  }
}
