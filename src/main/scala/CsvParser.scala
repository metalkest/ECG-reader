package fs

object CsvParser {
  def parse(lines: List[String]): List[Measurements] = {
    lines.map { line =>
      val parts = line.split(",")
      Measurements(parts(0).trim.toDouble, parts(1).trim.toDouble)
    }
  }
}
