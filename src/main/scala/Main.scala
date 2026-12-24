package fs

import java.nio.file.Path

/** Runs the example CSV reader and prints its results using a hard-coded path. */
@main
def main(): Unit = {
  val fs = new RealFilesystem()
  val path = Path.of("examples/wrong_format_only.csv")
  printData(path, fs)

  /**
    * Reads and prints the optional header, measurements, and parsing errors.
    *
    * @param path
    *   CSV file to read
    * @param fs
    *   filesystem implementation used to read the file
    */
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
