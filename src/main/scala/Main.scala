package fs

import java.nio.file.Path

@main
def main(): Unit = {
  val fs = new RealFilesystem()
  val path = Path.of("examples/mixed_with_errors.csv")
  val lines = fs.readLines(path)
  val (measurements, errors) = CsvParser.parse(lines)

  measurements.foreach { case Measurements(x, y) =>
    println(s"x: $x, y: $y")
  }
  errors.foreach(println)
}

