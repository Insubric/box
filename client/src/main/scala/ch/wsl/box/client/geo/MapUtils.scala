package ch.wsl.box.client.geo

import ch.wsl.box.client.Context.services
import ch.wsl.box.client.geo.OlTypes.{BoxBaseLayer, BoxFeatureType, BoxProperyType, BoxVectorSourceType}
import ch.wsl.box.client.services.BrowserConsole
import ch.wsl.box.model.shared.{GeoJson, JSONID}
import ch.wsl.box.model.shared.GeoJson._
import ch.wsl.box.model.shared.geo.{DbVector, MapLayerMetadata, WMTS}
import io.circe._
import io.circe.scalajs.{convertJsToJson, convertJsonToJs}
import io.circe.syntax.EncoderOps
import org.scalablytyped.runtime.StringDictionary
import org.scalajs.dom
import scalatags.JsDom.all.s
import scribe.Logging
import ch.wsl.typings.ol.coordinateMod.Coordinate
import ch.wsl.typings.ol.geomSimpleGeometryMod.SimpleGeometry
import ch.wsl.typings.ol.layerLayerMod.Layer
import ch.wsl.typings.ol.layerTileMod.TileLayer
import ch.wsl.typings.ol.mapBrowserEventMod.MapBrowserEvent
import ch.wsl.typings.ol.renderEventMod.RenderEvent
import ch.wsl.typings.ol.styleCircleMod.CircleStyle
import ch.wsl.typings.ol.styleMod.{Circle, Stroke, Style}
import ch.wsl.typings.ol.{featureMod, formatGeoJSONMod, formatMod, geomGeometryMod, geomMod, layerBaseMod, layerBaseTileMod, layerMod, mod, observableMod, projMod, sourceMod, sourceWmtsMod, styleCircleMod, styleFillMod, styleMod, styleStrokeMod, styleStyleMod}
import org.scalajs.dom.Event

import java.util.{Date, UUID}
import scala.concurrent.{Future, Promise}
import scala.scalajs.js
import scala.scalajs.js.|._
import scala.util.Try

object MapUtils extends Logging {

  val BOX_LAYER_ID = "box_layer_id"

  def loadWmtsLayer(id:UUID, capabilitiesUrl: String, layer: String, time: Option[String],zIndex: Int = 0): Future[BoxBaseLayer] = {

    val result = Promise[BoxBaseLayer]()

    logger.info(s"Loading WMTS layer $layer")

    val xhr = new dom.XMLHttpRequest()

    xhr.open("GET", capabilitiesUrl)

    xhr.onload = { (e: dom.Event) =>
      if (xhr.status == 200) {
        logger.info(s"Recived WMTS layer $layer")
        val capabilities = new formatMod.WMTSCapabilities().read(xhr.responseText)
        val wmtsOptions = sourceWmtsMod.optionsFromCapabilities(capabilities, js.Dictionary(
          "layer" -> layer
        )).asInstanceOf[sourceWmtsMod.Options]



        time.foreach { t =>
          wmtsOptions .setDimensions(js.Dictionary("Time" -> t))
        }

        val wmts = new layerMod.Tile[sourceMod.WMTS](layerBaseTileMod.Options[sourceMod.WMTS]()
          .setSource(new sourceMod.WMTS(wmtsOptions))
          .setZIndex(zIndex)
          .setProperties(StringDictionary((BOX_LAYER_ID, id.toString)))
        ).asInstanceOf[BoxBaseLayer]
        result.success(wmts)
      }
    }
    xhr.onerror = { (e: dom.Event) =>
      logger.warn(s"Get capabilities error: ${xhr.responseText}")
      result.failure(new Exception(xhr.responseText))
    }
    xhr.send()


    result.future
  }

  def parseCoordinates(projections:BoxMapProjections,coord: String): Option[Coordinate] = {


    val separators = Seq(',', ';', ' ')
    val tokens = separators.foldLeft(Seq(coord.replace("'", "")))((acc, sep) => acc.flatMap(_.trim.split(sep)))


    Try {
      val x = tokens(0).trim.toDouble
      val y = tokens(1).trim.toDouble

      val points = projections.projections.map { case (name, proj) =>

        val minLng = proj.getExtent()(0)
        val minLat = proj.getExtent()(1)
        val maxLng = proj.getExtent()(2)
        val maxLat = proj.getExtent()(3)


        val point = if (x >= minLat && x <= maxLat && y >= minLng && y <= maxLng) {
          Some(js.Array(y, x))
        } else if (y >= minLat && y <= maxLat && x >= minLng && x <= maxLng) {
          Some(js.Array(x, y))
        } else {
          None
        }

        val projectedPoint = point.map { p =>
          projMod.transform(p, proj, projections.defaultProjection)
        }

        logger.info(s"Tokens: $tokens x:$x y:$y original: $point projected: $projectedPoint for projection: $name")

        (name, projectedPoint)

      }.filter(_._2.isDefined)

      points.find(_._1 == projections.default.name).orElse(points.headOption).get._2.get


    }.toOption

  }

  def coordsToGeoJson(c: Coordinate,crs:CRS): GeoJson.Feature = {
    GeoJson.Feature(GeoJson.Point(Coordinates(c(0), c(1)), crs))
  }

  def getFeatures(map: mod.Map,e: MapBrowserEvent[_]): js.Array[BoxFeatureType] = {
    map.getFeaturesAtPixel(e.pixel).flatMap {
      case x: BoxFeatureType => Some(x)
      case _ => None
    }
  }

  def getFeature(map: mod.Map,e: MapBrowserEvent[_]): Option[BoxFeatureType] = {
    map.forEachFeatureAtPixel(e.pixel,(x,_,_) => x)
  }.toOption.map(_.asInstanceOf[BoxFeatureType])

  def toJsonId(map: mod.Map,keys:Seq[String],e: MapBrowserEvent[_]): Option[JSONID] = {
    val feature = MapUtils.getFeature(map, e)

    import io.circe.generic.auto._

    for {
      clicked <- feature
      js <- convertJsToJson(clicked.getProperties().asInstanceOf[js.Any]).toOption
    } yield JSONID.fromData(js,keys)
  }

  def toJsonIds(map: mod.Map,keys:Seq[String],e: MapBrowserEvent[_]): Seq[JSONID] = {
    val features = MapUtils.getFeatures(map, e)

    import io.circe.generic.auto._

    for {
      clicked <- features.toSeq
      js <- convertJsToJson(clicked.getProperties().asInstanceOf[js.Any]).toOption
    } yield JSONID.fromData(js,keys)
  }

  def geomToString(g: Geometry,precision:Option[Double],formatters:Option[MapFormatters]): String = {
    val _precision = precision.getOrElse(0.0)
    formatters match {
      case Some(value) => value.geomToString(_precision, services.clientSession.lang())(g)
      case None => {
        val center = Try {
          val jtsGeom = new ch.wsl.typings.jsts.mod.io.WKTReader().read(g.toString(_precision))
          val centroid = jtsGeom.getCentroid()
          s" (centroid: ${GeoJson.approx(_precision, centroid.getX())},${GeoJson.approx(_precision, centroid.getY())})"
        }.getOrElse("")

        g match {
          case GeoJson.Point(coordinates, crs) => g.toString(_precision)
          case GeoJson.LineString(coordinates, crs) => "LineString" + center //asString(line)
          case GeoJson.Polygon(coordinates, crs) => "Polygon" + center // asString(polygon)
          case GeoJson.MultiPoint(coordinates, crs) => "MultiPoint" + center // asString(multiPoint)
          case GeoJson.MultiLineString(coordinates, crs) => "MultiLineString" + center //asString(multiLine)
          case GeoJson.MultiPolygon(coordinates, crs) => "MultiPolygon" + center //asString(multiPolygon)
          case GeoJson.GeometryCollection(geometries, crs) => "GeometryCollection" + center //g.toString(precision)
        }
      }
    }
  }

  def area(geometries:Seq[Geometry],precision:Double = 1):Double = {
    val total = geometries.map {
      case GeoJson.Empty => 0.0
      case Point(coordinates, crs) => 0.0
      case LineString(coordinates, crs) => 0.0
      case p:Polygon => areaPolygon(p,precision)
      case MultiPoint(coordinates, crs) => 0.0
      case MultiLineString(coordinates, crs) => 0.0
      case p:MultiPolygon => areaMultipolygon(p,precision)
      case GeometryCollection(geometries, crs) => area(geometries,precision)
    }.sum
    approx(precision,total)
  }

  def areaPolygon(poly:GeoJson.Polygon,precision:Double = 1) = {
    val jtsGeom = new ch.wsl.typings.jsts.mod.io.WKTReader().read(poly.toString(0.01))
    logger.debug(s"Polygon area ${poly.toString(0.01)} ${jtsGeom} ${jtsGeom.getArea()}")
    GeoJson.approx(precision,jtsGeom.getArea())
  }

  def areaMultipolygon(multipoly:GeoJson.MultiPolygon,precision:Double = 1) = {
    val jtsGeom = new ch.wsl.typings.jsts.mod.io.WKTReader().read(multipoly.toString(0.01))
    logger.debug(s"Mutlipolygon area ${jtsGeom.getArea()}")
    GeoJson.approx(precision,jtsGeom.getArea())
  }



  def vectorSourceGeoms(vectorSource:BoxVectorSourceType,defaultProjection:String): Option[FeatureCollection] = {
    val geoJson = new formatGeoJSONMod.default().writeFeaturesObject(vectorSource.getFeatures().map(_.asInstanceOf[ch.wsl.typings.ol.renderFeatureMod.default]))
    for{
      json <- convertJsToJson(geoJson.asInstanceOf[js.Any]).toOption
      // Maunually attach CRS since the standard in not well defined
      j <- attachCRS(json,CRS(defaultProjection))
      result <- FeatureCollection.decode(j).toOption
    } yield result
  }

  def attachCRS(json:Json,crs:CRS):Option[Json] = {
    val jsonWithCRS = json.hcursor.downField("features").withFocus { featJs =>
        featJs.as[Seq[Json]].toOption.toSeq.flatten.map { feat =>
          feat.deepMerge(Json.fromFields(Map("geometry" -> Json.fromFields(Map("crs" -> crs.asJson)))))
        }.asJson
      }.top
    jsonWithCRS
  }

  def factorGeometries(geometries:Seq[Geometry],features:MapParamsFeatures, crs:CRS):Option[Geometry] = {
    val result = geometries.length match {
      case 0 => {
        None
      }
      case 1 => {
        Some(geometries.head)
      }
      case _ => {
        val multiPoint = geometries.map {
          case g: Point => Some(Seq(g.coordinates))
          case g: MultiPoint => Some(g.coordinates)
          case _ => None
        }
        val multiLine = geometries.map {
          case g: LineString => Some(Seq(g.coordinates))
          case g: MultiLineString => Some(g.coordinates)
          case _ => None
        }
        val multiPolygon = geometries.map {
          case g: Polygon => Some(Seq(g.coordinates))
          case g: MultiPolygon => Some(g.coordinates)
          case _ => None
        }

        val collection: Option[GeoJson.Geometry] = if (multiPoint.forall(_.isDefined) && features.multiPoint) {
          Some(MultiPoint(multiPoint.flatMap(_.get), crs))
        } else if (multiLine.forall(_.isDefined) && features.multiLine) {
          Some(MultiLineString(multiLine.flatMap(_.get), crs))
        } else if (multiPolygon.forall(_.isDefined) && features.multiPolygon) {
          Some(MultiPolygon(multiPolygon.flatMap(_.get), crs))
        } else if (features.geometryCollection) {
          Some(GeometryCollection(geometries, crs))
        } else {
          None
        }


        collection

      }
    }
    result
  }

  def boxFeatureToOlFeature(box:Feature): BoxFeatureType = {
    import io.circe.generic.auto._
    val ol = new formatGeoJSONMod.default().readFeature(convertJsonToJs(box.asJson).asInstanceOf[js.Object]).asInstanceOf[BoxFeatureType]
    box.properties.flatMap(_.apply("jsonid").flatMap(_.as[JSONID].toOption)).map(_.asString).foreach{ id =>
      if(id.nonEmpty) {
        ol.setId(id)
      } else {
        ol.setId(UUID.randomUUID().toString)
      }
    }
    ol
  }

  var listenerKey:ch.wsl.typings.ol.eventsMod.EventsKey = null

  def stopFlashing() = {
    ch.wsl.typings.ol.eventsMod.unlistenByKey(listenerKey)
  }

  def flash(feature: ch.wsl.typings.ol.featureMod.Feature[_,_], map: ch.wsl.typings.ol.mod.Map,layer:ch.wsl.typings.ol.layerMod.Vector[_,_]): Unit = {
    val period = 1000
    val start = new Date().getTime

    val flashGeom = feature.getGeometry().get.asInstanceOf[js.Dynamic].clone().asInstanceOf[ch.wsl.typings.ol.geomMod.Geometry]
    val flashGeom2 = feature.getGeometry().get.asInstanceOf[js.Dynamic].clone().asInstanceOf[ch.wsl.typings.ol.geomMod.Geometry]



    def animate(event: RenderEvent): Unit = {
      val frameState = event.frameState
      val elapsed = frameState.get.time - start

//      if (elapsed >= duration) {
//        ch.wsl.typings.ol.eventsMod.unlistenByKey(listenerKey)
//        return
//      }

      val vectorContext = ch.wsl.typings.ol.renderMod.getVectorContext(event)
      val vectorContext2 = ch.wsl.typings.ol.renderMod.getVectorContext(event)
      val elapsedRatio = elapsed / period - (elapsed / period).toInt
      // radius will be 5 at start and 20 at end.
      val radius = ch.wsl.typings.ol.easingMod.easeOut(elapsedRatio) * 15 + 5
      val opacity = ch.wsl.typings.ol.easingMod.easeOut(1 - elapsedRatio)

      val style = new Style( ch.wsl.typings.ol.styleStyleMod.Options().setImage(
        new Circle(styleCircleMod.Options(radius)
          .setStroke(new Stroke( ch.wsl.typings.ol.styleStrokeMod.Options()
            .setColor(s"rgba(85, 10, 33, $opacity)")
            .setWidth(1 + opacity)
          ))
        ).asInstanceOf[ch.wsl.typings.ol.imageMod.default]
      ) )

      val styleFIX = new Style( ch.wsl.typings.ol.styleStyleMod.Options().setImage(
        new Circle(styleCircleMod.Options(10)
          .setStroke(new Stroke( ch.wsl.typings.ol.styleStrokeMod.Options()
            .setColor(s"rgba(85,10,33, 1)")
            .setWidth(1)
          ))
          .setFill(new styleMod.Fill(styleFillMod.Options().setColor("rgba(85,10,33,0.6)")))
        ).asInstanceOf[ch.wsl.typings.ol.imageMod.default]
      ) )

      vectorContext.setStyle(style)
      vectorContext.drawGeometry(flashGeom)

      vectorContext.setStyle(styleFIX)
      vectorContext.drawGeometry(flashGeom2)


      // tell OpenLayers to continue postrender animation
      map.render()
    }
    if(listenerKey != null) ch.wsl.typings.ol.eventsMod.unlistenByKey(listenerKey)
    listenerKey = layer.onInternal("postrender", (event) => animate(event.asInstanceOf[RenderEvent])).asInstanceOf[ch.wsl.typings.ol.eventsMod.EventsKey]
    map.render()

  }

  def getCoordinates(f:BoxFeatureType):Option[Coordinate] = {
    f.getGeometry().toOption.flatMap {
      case t:geomMod.Point => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.MultiPoint => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.Circle => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.LineString => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.MultiLineString => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.Polygon => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case t:geomMod.MultiPolygon => Some(t.getCoordinates().asInstanceOf[Coordinate])
      case _ => None
    }
  }


  implicit class EnanchedMap(map: mod.Map) {



    def layerOf(id: UUID): Option[layerBaseMod.default[BoxProperyType]] = map.getLayers().getArray().find(_.getProperties().asInstanceOf[BoxProperyType].get(MapUtils.BOX_LAYER_ID).contains(id.toString))

    def layerOf(db: DbVector): Option[layerMod.Vector[BoxVectorSourceType,BoxFeatureType]] = layerOf(db.id).map(_.asInstanceOf[layerMod.Vector[BoxVectorSourceType,BoxFeatureType]])
    def layerOf(wmts: WMTS): Option[layerMod.Tile[_]] = layerOf(wmts.id).map(_.asInstanceOf[layerMod.Tile[_]])


    def sourceOf(db: DbVector): Option[BoxVectorSourceType] = layerOf(db).map(_.getSource().asInstanceOf[BoxVectorSourceType])
  }



}
