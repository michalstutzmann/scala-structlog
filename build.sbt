val Scala2Version = "2.13.18"
val Scala3Version = "3.3.7"
val Slf4jVersion = "2.0.20"
val LogbackVersion = "1.6.10"
val Json4sScala2Version = "3.6.7"
val Json4sScala3Version = "4.0.7"
val ConfigVersion = "1.4.9"
val LogbackHoconVersion = "0.3.0"
val ScalaTestVersion = "3.2.19"

lazy val root = (project in file("."))
  .enablePlugins(ScalafmtPlugin)
  .settings(
    name := "scala-structlog",
    organization := "com.github.mwegrz",
    scalaVersion := Scala2Version,
    crossScalaVersions := Seq(Scala2Version, Scala3Version),
    // Parallel suites can receive a temporary SLF4J logger while Logback initializes.
    Test / parallelExecution := false,
    scalacOptions ++= Seq("-deprecation"),
    libraryDependencies ++= {
      val isScala3 = scalaBinaryVersion.value == "3"
      val json4sVersion = if (isScala3) Json4sScala3Version else Json4sScala2Version
      Seq(
        "org.slf4j" % "slf4j-api" % Slf4jVersion % Optional,
        "ch.qos.logback" % "logback-classic" % LogbackVersion % Optional,
        "org.json4s" %% "json4s-native" % json4sVersion % Optional,
        "com.typesafe" % "config" % ConfigVersion % Test,
        "com.github.mwegrz" % "logback-hocon" % LogbackHoconVersion % Test,
        "org.scalatest" %% "scalatest-funspec" % ScalaTestVersion % Test
      ) ++ Option.when(!isScala3)("org.scala-lang" % "scala-reflect" % scalaVersion.value)
    },
    // Publish settings
    publishTo := {
      if (isSnapshot.value) Some("central-snapshots" at "https://central.sonatype.com/repository/maven-snapshots/")
      else localStaging.value
    },
    publishMavenStyle := true,
    Test / publishArtifact := false,
    pomIncludeRepository := { _ =>
      false
    },
    licenses := Seq("Apache License, Version 2.0" -> uri("https://www.apache.org/licenses/LICENSE-2.0.html")),
    homepage := Some(uri("https://github.com/michalstutzmann/scala-structlog")),
    scmInfo := Some(
      ScmInfo(
        uri("https://github.com/michalstutzmann/scala-structlog"),
        "scm:git@github.com:michalstutzmann/scala-structlog.git"
      )
    ),
    developers := List(
      Developer(
        id = "michalstutzmann",
        name = "Michal Stutzmann",
        email = null,
        url = uri("https://github.com/michalstutzmann")
      )
    )
  )
