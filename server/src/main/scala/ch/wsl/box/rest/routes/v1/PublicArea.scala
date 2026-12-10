package ch.wsl.box.rest.routes.v1

import akka.actor.ActorSystem
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.server.Route
import akka.stream.Materializer
import ch.wsl.box.jdbc.Connection
import ch.wsl.box.model.boxentities.BoxPublicEntities
import ch.wsl.box.rest.utils.{Auth, JSONSupport, UserProfile}
import ch.wsl.box.jdbc.PostgresProfile.api._
import ch.wsl.box.model.shared.{EntityKind, IsPublic}
import ch.wsl.box.rest.metadata.FormMetadataFactory
import ch.wsl.box.rest.routes.{Form, Functions}
import ch.wsl.box.rest.runtime.Registry
import ch.wsl.box.rest.utils.JSONSupport.Light
import ch.wsl.box.services.Services
import io.circe.syntax.EncoderOps

import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

class PublicArea(implicit ec:ExecutionContext, mat:Materializer, system:ActorSystem,services:Services) {

  lazy val publicEntities:Future[Seq[BoxPublicEntities.Row]] = services.connection.adminDB.run(BoxPublicEntities.table.result)

  import akka.http.scaladsl.server.Directives._

  implicit val up = Auth.adminUserProfile

  import io.circe.generic.auto._
  import JSONSupport._
  import Light._

  def file:Route = pathPrefix("file") {
    pathPrefix(Segment) { entity =>
      pathPrefix(Segment) { field =>
        val route: Future[Route] = publicEntities.map{ pe =>
          pe.find(_.entity == entity).map(e => Registry().fileRoutes.routeForField(s"$entity.$field")) match {
            case Some(action) => action
            case None => complete(StatusCodes.NotFound,"Entity not found")
          }
        }
        onComplete(route) {
          case Success(value) => value
          case Failure(e) => {
            e.printStackTrace()
            complete(StatusCodes.InternalServerError,"error")
          }
        }
      }
    }
  }

  def function(implicit up:UserProfile) = pathPrefix("function") {
    Functions(public = true).route
  }

  def form:Route = pathPrefix(EntityKind.FORM.kind) {
    pathPrefix(Segment) { lang =>
      pathPrefix(Segment) { name =>
        val route: Future[Route] = FormMetadataFactory.hasGuestAccess(name).map {

            case Some((session,public_list)) => {
              implicit val s = session
              Form(name, lang, Registry(), FormMetadataFactory, EntityKind.FORM.kind,public_list).route
            }
            case _ => complete(StatusCodes.BadRequest, "The form is not public")

        }
        onComplete(route) {
          case Success(value) => value
          case Failure(e) => {
            e.printStackTrace()
            complete(StatusCodes.InternalServerError,"error")
          }
        }
      }
    }
  }

  def entityRoute:Route = pathPrefix(Segment) { entity =>
    import ch.wsl.box.rest.utils.JSONSupport._
    val route: Future[Route] = publicEntities.map{ pe =>
      pe.find(_.entity == entity).map(e => Registry().actions(e.entity)) match {
        case Some(action) => EntityRead(entity,action)
        case None => complete(StatusCodes.NotFound,"Entity not found")
      }
    }
    onComplete(route) {
      case Success(value) => value
      case Failure(e) => {
        e.printStackTrace()
        complete(StatusCodes.InternalServerError,"error")
      }
    }
  }


  def isPublic:Route = pathPrefix("is-public") {
    pathPrefix(Segment) { entityKind =>
      path(Segment) { entity =>
        get {

          val result = entityKind match {
            case EntityKind.ENTITY.kind => publicEntities.map{ _.find(_.entity == entity).map(x => IsPublic(x.insert,x.update, true)) }
            case EntityKind.FORM.kind => FormMetadataFactory.hasGuestAccess(entity).map{_.map{ case (_,public_list) => IsPublic(true,true,public_list)}}
            case _ => Future.successful(None)
          }
          complete(result.map(_.asJson))

        }
      }
    }
  }

  val route:Route = pathPrefix("public") {
    form ~
    file ~
    function ~
    isPublic ~
    pathPrefix("entity") { // keep same path structure than private API
      pathPrefix(Segment) { lang =>
        entityRoute
      }
    } ~
    entityRoute
  }


}
