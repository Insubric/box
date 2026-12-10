//addSbtPlugin("com.vmunier" % "sbt-web-scalajs" % "1.1.0")

addSbtPlugin("org.scala-js" % "sbt-scalajs" % "1.22.0")


addSbtPlugin("io.github.cquiroz" % "sbt-locales" % "4.2.0")

addSbtPlugin("com.eed3si9n" % "sbt-buildinfo" % "0.9.0")
addSbtPlugin("com.typesafe.play" % "sbt-twirl" % "1.5.2")
addSbtPlugin("org.portable-scala" % "sbt-scalajs-crossproject"  % "1.0.0")

addSbtPlugin("com.lumidion"   % "sbt-sonatype-central"  % "0.2.0")
addSbtPlugin("com.codecommit" % "sbt-github-packages" % "0.5.3")
addSbtPlugin("com.github.sbt" % "sbt-pgp" % "2.1.2")
addSbtPlugin("com.typesafe.sbt" % "sbt-git" % "1.0.0")

addSbtPlugin("org.scalablytyped.converter" % "sbt-converter" % "1.0.0-beta44")

addSbtPlugin("net.nmoncho" % "sbt-dependency-check" % "2.0.0")


addDependencyTreePlugin

libraryDependencies += "io.github.gmkumar2005" %% "scala-js-env-playwright" % "0.1.18"

