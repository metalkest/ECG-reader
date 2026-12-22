package fs

import java.nio.file.Path

class CsvParserTest extends munit.FunSuite {
  def parseFileMatches(path: String, expectedMeasurements: List[Measurements], expectedErrors: List[String]): Boolean =
    val lines = new RealFilesystem().readLines(Path.of(path))
    CsvParser.parse(lines) == (expectedMeasurements, expectedErrors)

  test("valid_basic.csv parses correctly") {
    assert(parseFileMatches(
      "examples/valid_basic.csv",
      List(Measurements(0.0, 1.2), Measurements(0.1, -0.5), Measurements(0.2, 2.35)),
      List()
    ))
  }

  test("wrong_format_only.csv returns only errors") {
    assert(parseFileMatches(
      "examples/wrong_format_only.csv",
      List(),
      List(
        "Warning: invalid number in line:1 {false,true} - was ignored",
        "Warning: Wrong format in line:2 {1.0;2.0} - was ignored",
        "Warning: Wrong format in line:3 {0.5, 1.0, 1.5} - was ignored",
        "Warning: Wrong format in line:4 {just_text} - was ignored"
      )
    ))
  }

  test("mixed_with_errors.csv parses valid measurements and errors") {
    assert(parseFileMatches(
      "examples/mixed_with_errors.csv",
      List(Measurements(0.0, 1.2), Measurements(0.4, 2.1)),
      List(
        "Warning: invalid number in line:1 {time,voltage} - was ignored",
        "Warning: invalid number in line:3 {abc, 2.0} - was ignored",
        "Warning: invalid number in line:4 {true, 1.5} - was ignored",
        "Warning: Wrong format in line:5 {0.1 1.3} - was ignored",
        "Warning: Wrong format in line:6 {0.2, 1.4, 9.9} - was ignored",
        "Warning: Wrong format in line:7 {0.3,} - was ignored",
        "Warning: invalid number in line:8 {, 1.6} - was ignored",
        "Warning: Wrong format in line:9 {} - was ignored"
      )
    ))
  }
}
