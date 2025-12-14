ThisBuild / scalaVersion := "3.3.4"
ThisBuild / version      := "0.1.0"
ThisBuild / organization := "com.example"

lazy val root = (project in file("."))
  .settings(
    name := "event-replay-server",
    // Dependencies for ZIO, HTTP and JSON handling
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio"          % "2.1.12",
      "dev.zio" %% "zio-http"     % "3.0.1",
      "dev.zio" %% "zio-json"     % "0.7.3",
      "dev.zio" %% "zio-test"     % "2.1.12" % Test,
      "dev.zio" %% "zio-test-sbt" % "2.1.12" % Test
    ),
    // Use zio-test as the test framework
    testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework")
  )