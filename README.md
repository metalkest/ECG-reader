# ECG-reader

ECG-reader parses and validates two-column ECG CSV data into `Measurements`, each containing an x and y value. It separates parsing from filesystem access and reports malformed input as warnings alongside any valid measurements.

## Getting Started

The project uses sbt 1.10.7 and Scala 3.10.0 (selected by the build). From the repository root, run the app and tests with:

```shell
sbt run
sbt test
```

`Main` currently reads `examples/wrong_format_only.csv`; it does not accept an input path as a command-line argument.

## Project Structure

- `src/main/scala/CsvParser.scala` — parses rows, extracts an optional header, and collects warnings.
- `src/main/scala/Measurements.scala` — defines the `Measurements(xUnit, yUnit)` value.
- `src/main/scala/Filesystem.scala` — defines the `Filesystem` interface and its `RealFilesystem` implementation for reading files.
- `src/main/scala/Main.scala` — reads the example CSV and prints its header, measurements, and warnings.
- `src/test/scala/fs/CsvParserTest.scala` — tests parsing, header detection, warnings, and line numbers using the example CSV files.

## CSV Format & Error Handling

Data rows are expected to contain exactly two comma-separated numeric values (`x,y`). Whitespace around values is trimmed. `CsvParser.extractHeader` treats the first line as a `header` when it is non-empty and every comma-separated value fails numeric conversion. With a header, data-row numbering starts at `offset` 2; without one, it starts at 1.

Rows with an invalid number or the wrong number of columns are returned in `errors` as warnings and ignored; valid rows still produce `Measurements`. They do not cause parsing to crash. A blank first line is not treated as a header; it is handled as a data row and reported as a warning.

## Design Decisions & Tradeoffs

- `CsvParser.parse` is pure: it accepts lines and returns `(List[Measurements], List[String], Option[String])` in that order. Keeping filesystem access separate makes parsing straightforward to test and usable without I/O.
- `extractHeader` uses a heuristic rather than a fixed header name: a non-empty first line whose comma-separated values all fail `toDoubleOption` is considered a header. As a result, a non-numeric invalid row such as `false,true` is also treated as a header, a known limitation.
- The `head.trim.nonEmpty` check prevents a blank first line from being mistaken for a header. The blank line remains an input row, so parsing reports it as a warning.
