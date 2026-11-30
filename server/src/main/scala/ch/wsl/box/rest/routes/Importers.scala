package ch.wsl.box.rest.routes

import akka.http.scaladsl.server.Directives.{path, pathPrefix}
import ch.wsl.box.jdbc.UserDatabase
import ch.wsl.box.model.shared.JSONMetadata
import ch.wsl.box.rest.io.xls.XLS
import ch.wsl.box.rest.logic.TableActions
import io.circe.Json
import akka.http.scaladsl.server.Directives._
import ch.wsl.box.services.Services

import scala.concurrent.ExecutionContext


trait Importers {

  def metadata:JSONMetadata
  def actions:TableActions[Json]
  val db:UserDatabase

  def importRoutes()(implicit ex:ExecutionContext,services:Services) = pathPrefix("import") {
    path("xlsx") {
      XLS.importXls(metadata,actions,db)
    }
  }

}
