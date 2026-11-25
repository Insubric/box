package ch.wsl.box.rest.routes

import java.net.{Inet4Address, InetAddress}
import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model.{ContentType, ContentTypes, HttpCharsets, HttpEntity, HttpRequest, MediaType, MediaTypes}
import akka.http.scaladsl.server.directives.ContentTypeResolver
import akka.http.scaladsl.server.{Directives, Route}
import akka.http.scaladsl.server.directives.ContentTypeResolver.Default
import boxInfo.BoxBuildInfo
import ch.wsl.box.model.shared.AvailableUIModule
import ch.wsl.box.rest.routes.File.BoxFile
import ch.wsl.box.rest.routes.enablers.twirl.Implicits._
import ch.wsl.box.rest.utils.IconGenerator
import ch.wsl.box.services.Services

/**
  *
  * Simple route to serve UI-client files
  * Statically serves files
  *
  */
object UI {

  import Directives._

  def resourcesAt(basePath:String) = pathPrefix(basePath) {
    extractUnmatchedPath { path =>
      val assetName = path.toString().substring(1)
      path.endsWith("wasm") match {
        case false => getFromResource(s"$basePath/$assetName")
        case true => getFromResource(s"$basePath/$assetName", contentType = ContentType.apply(MediaType.applicationBinary("wasm",MediaType.Compressible)))
      }

    }
  }

  def clientFiles(uiVersion:String)(implicit system:ActorSystem,services:Services):Route = {

    pathPrefix("icon") {
      pathPrefix("icon.png") {
        get{
          File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials,services.config.mainColor)),Some("image/png"),"icon.png"))
        }
      }
    } ~
    pathPrefix("apple-touch-icon.png") {
        get{
          File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials,services.config.mainColor,180,180,50)),Some("image/png"),"apple-touch-icon.png"))
        }
    } ~
    pathPrefix("favicon-32x32.png") {
      get{
        File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials,services.config.mainColor,32,32,16)),Some("image/png"),"favicon-32x32.png"))
      }
    } ~
    pathPrefix("favicon-16x16.png") {
      get{
        File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials,services.config.mainColor,16,16,8)),Some("image/png"),"favicon-16x16.png"))
      }
    } ~
    pathPrefix("screenshoot") {
      pathPrefix("wide.png") {
        get {
          File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials, services.config.mainColor, 1920,1080, 50)), Some("image/png"), "wide.png"))
        }
      } ~
      pathPrefix("narrow.png") {
        get {
          File.completeFile(BoxFile(Some(IconGenerator.withName(services.config.initials, services.config.mainColor, 750, 1334, 50)), Some("image/png"), "narrow.png"))
        }
      }
    } ~
    pathPrefix("pdf") {
      extractUnmatchedPath { e =>

        val contentTypeResolver = new ContentTypeResolver{
          override def apply(fileName: String): ContentType = {
            fileName match {
              case s"$file.mjs" => MediaTypes.`application/javascript`.toContentType(HttpCharsets.`UTF-8`)
              case _ => ContentTypeResolver.Default.apply(fileName)
            }
          }
        }
        getFromResource("pdfjs" + e)(contentTypeResolver)
      }
    } ~
    pathPrefix("manifest.webmanifest") {
      get {
        val manifest =
          s"""{
            |"$$schema": "https://json.schemastore.org/web-manifest-combined.json",
            |"theme_color" : "${services.config.mainColor}",
            |"background_color" : "${services.config.mainColor}",
            |"display" : "fullscreen",
            |"scope" : "${services.config.basePath}",
            |"start_url" : "${services.config.basePath}",
            |"name" : "${services.config.name}",
            |"short_name" : "${services.config.shortName}",
            |"icons": [
            |       {
            |            "src": "${services.config.basePath}icon/icon.png",
            |            "sizes": "512x512",
            |            "type": "image/png"
            |        }
            |],
            |"screenshots": [
            |   {
            |     "src": "screenshoot/wide.png",
            |      "sizes": "1920x1080",
            |      "type": "image/png",
            |      "form_factor": "wide",
            |      "label": "Application"
            |    },
            |    {
            |     "src": "screenshoot/narrow.png",
            |      "sizes": "750x1334",
            |      "type": "image/png",
            |      "form_factor": "narrow",
            |      "label": "Application"
            |    }
            | ]
            |}""".stripMargin
        complete(HttpEntity(ContentType(MediaType.applicationWithOpenCharset("manifest+json","webmanifest"),HttpCharsets.`UTF-8`) ,manifest))
      }
    } ~
    resourcesAt("ui") ~
    resourcesAt("public") ~
    get {
      complete {
        val module = if(services.config.localDb) AvailableUIModule.prod else AvailableUIModule.prodNoLocalDb
        ch.wsl.box.templates.html.index.render(uiVersion,module,services.config.frontendUrl,services.config.mainColor,services.config.matomo,services.config.bugsink)
      }
    }
  }
}
