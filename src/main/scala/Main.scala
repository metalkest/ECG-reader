package fs

import java.nio.file.Path

@main
def main(): Unit = {
  val fs = new RealFilesystem()
  val path = Path.of("examples/test.csv")
  val lines = fs.readLines(path)
  val measurements = CsvParser.parse(lines)
  measurements.map { measurement =>
    print(s"X: ${measurement.xUnit}, Y: ${measurement.yUnit}\n")
  }
  print("\n")
}
