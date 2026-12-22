name := "ECG-reader"
ThisBuild / scalaVersion := "3.10.0"
ThisBuild / scalacOptions ++= Seq("-explain", "-deprecation")
libraryDependencies += "org.scalameta" %% "munit" % "1.3.7" % Test
