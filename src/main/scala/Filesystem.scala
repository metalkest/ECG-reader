package fs

import java.nio.file.Path
import java.nio.file.Files
import scala.jdk.CollectionConverters.*

/**
  * Separates filesystem access from application logic so callers can use
  * alternate implementations, such as test doubles.
  */
trait Filesystem {
  /** @return whether `path` refers to a regular file */
  def isFile(path: Path): Boolean

  /** @return whether `path` refers to a directory */
  def isDirectory(path: Path): Boolean

  /** @return the lines read from `path` */
  def readLines(path: Path): List[String]
}

/** Implements [[Filesystem]] with real filesystem I/O. */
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
}