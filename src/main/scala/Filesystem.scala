package fs

import java.nio.file.Path
import java.nio.file.Files
import scala.collection.JavaConverters.asScalaBufferConverter

trait Filesystem {
  def isFile(path: Path): Boolean
  def isDirectory(path: Path): Boolean
  def readLines(path: Path): List[String]
}

class RealFilesystem extends Filesystem {
  def isFile(path: Path): Boolean = {
    Files.isRegularFile(path)
  }

  def isDirectory(path: Path): Boolean = {
    Files.isDirectory(path)
  }

  def readLines(path: Path): List[String] = {
    Files.readAllLines(path).asScala.toList
  }
  
  def extractor(path: Path): List[Measurements] = {
    val lines = readLines(path)
    val measurements = lines.map { line =>
      val parts = line.split(",")
      Measurements(parts(0).trim.toDouble, parts(1).trim.toDouble)
    }
    measurements
  }
  
  
}