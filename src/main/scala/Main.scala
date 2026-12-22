package fs

import java.nio.file.{Files, Path}

@main
def main(): Unit = {
  val fs = new RealFilesystem()
  val path = Path.of("examples/test.csv")
  val temp = fs.extractor(path)
  temp.map { measurement =>
    print(s"X: ${measurement.xUnit}, Y: ${measurement.yUnit}\n")
  }
  print("\n")
}
