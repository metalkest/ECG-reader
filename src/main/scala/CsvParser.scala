package fs

object CsvParser {
  def parse(lines: List[String]): List[Measurements] = {
    var i = 0
    lines.flatMap { line =>
      i += 1
      line.split(",") match {
        case Array(x, y) => (x.trim.toDoubleOption, y.trim.toDoubleOption) match {
          case (Some(x), Some(y)) => Some(Measurements(x, y))
          case _ =>
            println(s"Warning: invalid number in line:$i {$line} - was ignored")
            None
        }
        case _ =>
          println(s"Warning: Wrong format in line:$i {$line} - was ignored")
          None
      }
    }
  }
}
