package fs

import java.nio.file.Path

class CsvParserTest extends munit.FunSuite {
  /**
    * Checks whether parsing a CSV file produces the expected measurements,
    * warnings, and optional header.
    *
    * @param path
    *   path to the CSV file
    * @param expectedMeasurements
    *   measurements expected from the file
    * @param expectedErrors
    *   warnings expected from the file
    * @param expectedHeader
    *   header expected from the file, if any
    */
  def parseFileMatches(
      path: String,
      expectedMeasurements: List[Measurements],
      expectedErrors: List[String],
      expectedHeader: Option[String]
  ): Boolean =
    val lines = new RealFilesystem().readLines(Path.of(path))
    CsvParser.parse(lines) == (expectedMeasurements, expectedErrors, expectedHeader)

  // Verifies numeric data on the first line is parsed without treating it as a header.
  test("valid_basic.csv parses correctly") {
    assert(
      parseFileMatches(
        "examples/valid_basic.csv",
        List(
          Measurements(0.0, 1.2),
          Measurements(0.1, -0.5),
          Measurements(0.2, 2.35)
        ),
        List(),
        None
      )
    )
  }

  // Verifies a non-numeric first line is extracted as a header and remaining errors use offset 2.
  test("wrong_format_only.csv returns only errors") {
    assert(
      parseFileMatches(
        "examples/wrong_format_only.csv",
        List(),
        List(
          "Warning: Wrong format in line:2 {1.0;2.0} - was ignored",
          "Warning: Wrong format in line:3 {0.5, 1.0, 1.5} - was ignored",
          "Warning: Wrong format in line:4 {just_text} - was ignored"
        ),
        Some("false,true")
      )
    )
  }

  // Verifies a textual header is extracted while subsequent warnings retain their offset-2 line numbers.
  test("mixed_with_errors.csv parses valid measurements and errors") {
    assert(
      parseFileMatches(
        "examples/mixed_with_errors.csv",
        List(Measurements(0.0, 1.2), Measurements(0.4, 2.1)),
        List(
          "Warning: invalid number in line:3 {abc, 2.0} - was ignored",
          "Warning: invalid number in line:4 {true, 1.5} - was ignored",
          "Warning: Wrong format in line:5 {0.1 1.3} - was ignored",
          "Warning: Wrong format in line:6 {0.2, 1.4, 9.9} - was ignored",
          "Warning: Wrong format in line:7 {0.3,} - was ignored",
          "Warning: invalid number in line:8 {, 1.6} - was ignored",
          "Warning: Wrong format in line:9 {} - was ignored"
        ),
        Some("time,voltage")
      )
    )
  }

  // Verifies parsing no lines returns empty results and no header.
  test("empty input returns empty results") {
    assertEquals(CsvParser.parse(Nil), (Nil, Nil, None))
  }

  // Verifies a blank first line is not treated as a header and parsing does not crash.
  test("blank first line does not produce a header") {
    assertEquals(CsvParser.parse(List("", "0.0,1.2"))._3, None)
  }
}
