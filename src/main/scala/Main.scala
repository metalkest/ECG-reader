package fs

import java.nio.file.Path

@main
def main(): Unit = {
  val fs = new RealFilesystem()
  val path = Path.of("examples/wrong_format_only.csv")
  printData(path, fs)

  def printData(path: Path, fs: Filesystem): Unit = {

    val lines = fs.readLines(path)
    val (measurements, errors, header) = CsvParser.parse(lines)

    header.foreach(println)

    measurements.foreach { case Measurements(x, y) =>
      println(s"x: $x, y: $y")
    }
    errors.foreach(println)
  }
}
