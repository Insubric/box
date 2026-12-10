package ch.wsl.box.client.views.components.widget

import ch.wsl.box.client.Context

import java.time.{Instant, LocalDate, LocalDateTime, LocalTime, OffsetDateTime, ZoneOffset, ZonedDateTime}
import io.circe.Json
import io.udash.bootstrap.BootstrapStyles
import io.udash._
import ch.wsl.box.shared.utils.JSONUtils._
import io.circe._
import io.circe.syntax._
import ch.wsl.box.client.services.{BrowserConsole, ClientConf}
import ch.wsl.box.client.styles.BootstrapCol
import ch.wsl.box.model.shared.{JSONField, JSONFieldTypes, JSONLookup, WidgetsNames}
import ch.wsl.box.shared.utils.{DateTimeFormatters, JSONUtils}
import io.udash.bindings.modifiers.Binding
import io.udash.properties.single.Property
import org.scalajs.dom.raw.HTMLInputElement
import org.scalajs.dom.{Event, KeyboardEvent}
import scalacss.internal.StyleA
import scalatags.JsDom
import scribe.Logging
import ch.wsl.typings.flatpickr.anon.kinkeyCustomLocaledefault
import ch.wsl.typings.flatpickr.distTypesLocaleMod.{CustomLocale, Locale}
import ch.wsl.typings.flatpickr.distTypesOptionsMod.Hook
import ch.wsl.typings.flatpickr.mod.flatpickr.Options.DateOption

import java.util
import scala.concurrent.{ExecutionContext, Future}
import scala.scalajs.js
import scala.util.Try
import scala.scalajs.js.JSConverters._
import scala.scalajs.js.|

object FieldTypes {
  sealed trait FieldType
  case object DateTimeTZ extends FieldType
  case object DateTime extends FieldType
  case object Date extends FieldType
  case object Time extends FieldType
}


trait DateTimeWidget[T] extends Widget with HasData with Logging{

  import scalatags.JsDom.all._
  import io.udash.css.CssView._
  import scalacss.ScalatagsCss._

  def toJs(obj:T):js.Date

  val fieldType:FieldTypes.FieldType
  val dateTimeFormatters:DateTimeFormatters[T]
  val data:Property[Json]
  val id:ReadableProperty[Option[String]]
  val range:Boolean
  val allData:ReadableProperty[Json]

  /**
   * Tasform the label in data
   *
   * @param str
   * @param ec
   * @return
   */
  override def fromLabel(str: String)(implicit ec: ExecutionContext): Future[Json] = Future.successful{
   dateTimeFormatters.parse(str).map(x => dateTimeFormatters.format(x).asJson).getOrElse(Json.Null)
  }

  val formatFlatpicker = field.params.flatMap(_.getOpt("formatFlatpicker"))

  val defaultFrom = field.params.flatMap(_.getOpt("defaultFrom"))

  val fullWidth = field.params.exists(_.js("fullWidth") == true.asJson)

  private val locale: CustomLocale = {
    val l = Context.services.clientSession.lang() match {
      case "it" => ch.wsl.typings.flatpickr.distL10nItMod.default.it.get
      case "fr" => ch.wsl.typings.flatpickr.distL10nFrMod.default.fr.get
      case "de" => ch.wsl.typings.flatpickr.distL10nDeMod.default.de.get
      case _ => ch.wsl.typings.flatpickr.distL10nMod.default.default
    }
    l.setFirstDayOfWeek(1)
    l.setRangeSeparator(" → ")
    l
  }

  override def edit(nested:Binding.NestedInterceptor) = editMe()
  override protected def show(nested:Binding.NestedInterceptor): JsDom.all.Modifier = showMe(field.title,nested)

  val formatted:ReadableProperty[String] = data.transform{ js =>

    dateTimeFormatters.parse(js.string).map(v => dateTimeFormatters.format(v,field,DateTimeWidget.locale) ).getOrElse("")
  }

  private def tzFromCurrent():Option[ZoneOffset] = {
    fieldType match {
      case FieldTypes.DateTimeTZ => dateTimeFormatters.parse(data.get.string) match {
        case Some(value) => dateTimeFormatters.tz(value)
        case None => Some(OffsetDateTime.now().getOffset)
      }
      case _ => None
    }
  }

  private def strToTime(s:String,r:Boolean): Array[js.Date] = {

    logger.debug(s"strToTime $s range: $r, parsed: ${dateTimeFormatters.parse(s,tzFromCurrent())} widget field $fieldType")
    dateTimeFormatters.parse(s,tzFromCurrent()).toSeq.flatMap{ parsed =>
      val timestamp = dateTimeFormatters.format(parsed)
      logger.debug(s"Parsed timestamp $parsed")
      (r,s.length,fieldType) match {
        case (_,_,FieldTypes.Time) => Array(toJs(parsed))
        case (false, _,_) => Array(toJs(parsed))
        case (true, x,_) if x > 7 => Array(toJs(parsed))
        case (true, x,_) if x > 4 => { //month interval
          logger.info(s"Expand month")
          val nextMonth = toJs(dateTimeFormatters.nextMonth(parsed))
          Array(toJs(parsed),nextMonth)
        }
        case (true, x,_) => { //year interval
          logger.info(s"Expand year")
          val nextYear = toJs(dateTimeFormatters.nextYear(parsed))
          Array(toJs(parsed),nextYear)
        }
      }
    }
  }.toArray //cannot do toArray directly because array need the typetag to be constructed

  def toDateOption(d:js.Date):DateOption = d.asInstanceOf[DateOption]

  protected def toDate(jsonDate:Json,range:Boolean):Array[DateOption] = {
    logger.info(s"toDate $jsonDate")
    if(jsonDate == Json.Null) return Array()
    val str = jsonDate.string.trim
    if(str == "") return Array()




    val result = if(range) {

      val tokens = str.split(locale.rangeSeparator.getOrElse("to")).map(_.trim)
      if(tokens.length > 1)
        tokens.flatMap(t => strToTime(t,false))
      else
        strToTime(str,true)
    } else {
      strToTime(str,false)
    }

    result.map(toDateOption)


  }


  override def showOnTable(nested:Binding.NestedInterceptor): JsDom.all.Modifier = nested(bind(formatted))

  protected def showMe(modelLabel:String,nested:Binding.NestedInterceptor):Modifier = autoRelease(WidgetUtils.showNotNull(data,nested){ p =>
    div(ClientConf.style.fieldContainerRead,
      if (modelLabel.length > 0) label(modelLabel) else {},
      nested(bind(formatted))
    ).render
  })

  protected def editMe() = {

    val tooltip = WidgetUtils.addTooltip(field.tooltip) _

    div(ClientConf.style.fieldContainerWrite,
      if (field.title.length > 0) WidgetUtils.toLabel(field,WidgetUtils.LabelRight, false) else {},
      tooltip(picker(fullWidth))._1,
    ).render
  }


  override def editOnTable(nested:Binding.NestedInterceptor): JsDom.all.Modifier = picker(true)

  protected def picker(fullwidth:Boolean):HTMLInputElement = {



    var flatpicker:ch.wsl.typings.flatpickr.mod.flatpickr.Instance = null

    def handleDate(d:Json,force:Boolean = false): Unit = {
      logger.debug(s"handleDate $d $force")
      if(range) {
        val dates = toDate(d,range).toJSArray
        flatpicker.setDate(dates,force)
      } else {
        toDate(d,range).headOption match {
          case Some(date) => {
            logger.debug(s"flatpicker setting date: $date")
            flatpicker.setDate(date,force)
          }
          case None => flatpicker.clear(force)
        }
      }
    }

    val style = fullwidth match {
      case true => ClientConf.style.dateTimePickerFullWidth
      case false => ClientConf.style.dateTimePicker
    }

    val picker = input(
      color.black,
      style,WidgetUtils.toNullable(field.nullable),
      onkeydown := { (e: KeyboardEvent) =>
        logger.debug(s"Piker onkeydown with data ${data.get} with e:${e.keyCode}")

        e.keyCode match {
          case 13 => {
            handleDate(e.target.asInstanceOf[HTMLInputElement].value.asJson, true)
            flatpicker.close()
          }
          case _ => {}
        }
      },
      onclick := { (e:Event) =>
        logger.debug(s"Piker onclick with data ${data.get}")
        if(data.get == Json.Null) {
          val defaultDate = for{
            field <- defaultFrom
            jsDate <- allData.get.jsOpt(field)
          } yield jsDate

          defaultDate match {
            case Some(date) => handleDate(date,true)
            case None => data.set(dateTimeFormatters.format(dateTimeFormatters.now()).asJson)
          }
        }
      },
      onblur := { (e: Event) =>
        logger.debug(s"Piker onblur with data ${data.get}")
        e.preventDefault()
        handleDate(e.target.asInstanceOf[HTMLInputElement].value.asJson, true)
      },
    ).render
    var changeListener:Registration = null



    def setListener(immediate: Boolean, flatpicker:ch.wsl.typings.flatpickr.distTypesInstanceMod.Instance) = {
      changeListener = data.listen({ d =>
        logger.info(s"Changed model to $d")
        handleDate(d)
      },immediate)
    }



    //scala.scalajs.js.Function4[scala.scalajs.js.Array[ch.wsl.typings.flatpickr.globalsMod.global.Date],String,ch.wsl.typings.flatpickr.instanceMod.Instance,Any | Unit,Unit]
    val onChange:Hook = (
                          selectedDates:js.Array[ch.wsl.typings.flatpickr.distTypesGlobalsMod.global.Date],
                          dateStr:String,
                          instance: ch.wsl.typings.flatpickr.distTypesInstanceMod.Instance,
                          _data:js.UndefOr[Any]) => {
      changeListener.cancel()
      logger.info(s"flatpickr on change $dateStr, selectedDates: $selectedDates $instance ${_data}")
      if(dateStr == "") {
        data.set(Json.Null)
      } else {
        DateTimeFormatters.intervalParser(x => dateTimeFormatters.parse(x, tzFromCurrent()), dateStr) match {
          case Nil => data.set(Json.Null)
          case l => data.set(l.map(x => dateTimeFormatters.format(x)).mkString(DateTimeFormatters.separator).asJson)
        }
      }
      setListener(false, instance)
    }





    val options = ch.wsl.typings.flatpickr.distTypesOptionsMod.Options()
      .setAllowInput(true)
      .setDisableMobile(true)
      .setLocale(locale)
      .setOnChange(onChange)

    formatFlatpicker.foreach{ f =>
      options.setDateFormat(f)
    }



    if(range) {
      options.setMode(ch.wsl.typings.flatpickr.flatpickrStrings.range)
    }

    fieldType match {
      case FieldTypes.DateTimeTZ => options.setEnableTime(true).setTime_24hr(true)
      case FieldTypes.DateTime => options.setEnableTime(true).setTime_24hr(true)
      case FieldTypes.Date => options.setEnableTime(false).setNoCalendar(false)
      case FieldTypes.Time => options.setEnableTime(true).setTime_24hr(true).setNoCalendar(true).setDateFormat("H:i")
    }

    flatpicker = ch.wsl.typings.flatpickr.mod.default(picker,options)

    setListener(true,flatpicker)


    picker

  }
}


object DateTimeWidget extends Logging {

  def locale = Context.services.clientSession.lang() match {
    case "it" => java.util.Locale.ITALIAN
    case "de" => java.util.Locale.GERMAN
    case "fr" => java.util.Locale.FRENCH
    case _ => java.util.Locale.ENGLISH
  }

  def toLabel[T](json:Json,field:JSONField, formatter: => DateTimeFormatters[T])(implicit d:Decoder[T]) = Future.successful{
    json.as[T] match {
      case Left(value) => {
        logger.warn(value.getMessage())
        json
      }
      case Right(value) => Json.fromString(formatter.format(value,field,locale))
    }
  }

  case class Date(id: ReadableProperty[Option[String]], field: JSONField, data: Property[Json], allData: ReadableProperty[Json], range:Boolean = false) extends DateTimeWidget[LocalDate] {
    override val fieldType = FieldTypes.Date
    override val dateTimeFormatters: DateTimeFormatters[LocalDate] = DateTimeFormatters.date

    override def toJs(obj: LocalDate): js.Date = new js.Date(obj.toString())
  }

  object Date extends ComponentWidgetFactory {
    override def name: String = WidgetsNames.datepicker
    override def create(params: WidgetParams): Widget = Date(params.id,params.field,params.prop,params.allData)
    override def toUserReadableData(json: Json, field: JSONField, lookup: Future[Seq[JSONLookup]])(implicit ex: ExecutionContext): Future[Json] = toLabel(json,field,DateTimeFormatters.date)
  }


  case class DateTimeTZ(id: ReadableProperty[Option[String]], field: JSONField, data: Property[Json], allData: ReadableProperty[Json], range:Boolean = false) extends DateTimeWidget[OffsetDateTime] {
    override val fieldType = FieldTypes.DateTimeTZ
    override val dateTimeFormatters: DateTimeFormatters[OffsetDateTime] = DateTimeFormatters.timestamptz

    override def toJs(obj: OffsetDateTime): js.Date = new js.Date(obj.toString())

  }

  object DateTimeTZ extends ComponentWidgetFactory {
    override def name: String = WidgetsNames.datetimetzPicker
    override def create(params: WidgetParams): Widget = DateTimeTZ(params.id,params.field,params.prop,params.allData)

    override def toUserReadableData(json: Json, field: JSONField, lookup: Future[Seq[JSONLookup]])(implicit ex: ExecutionContext): Future[Json] = toLabel(json,field,DateTimeFormatters.timestamptz)
  }


  case class DateTime(id: ReadableProperty[Option[String]], field: JSONField, data: Property[Json], allData: ReadableProperty[Json], range:Boolean = false) extends DateTimeWidget[LocalDateTime] {
    override val fieldType = FieldTypes.DateTime
    override val dateTimeFormatters: DateTimeFormatters[LocalDateTime] = DateTimeFormatters.timestamp

    override def toJs(obj: LocalDateTime): js.Date = new js.Date(obj.toString())
  }

  object DateTime extends ComponentWidgetFactory {
    override def name: String = WidgetsNames.datetimePicker
    override def create(params: WidgetParams): Widget = DateTime(params.id,params.field,params.prop,params.allData)

    override def toUserReadableData(json: Json, field: JSONField, lookup: Future[Seq[JSONLookup]])(implicit ex: ExecutionContext): Future[Json] = toLabel(json,field,DateTimeFormatters.timestamp)
  }


  object Time extends ComponentWidgetFactory {
    override def name: String = WidgetsNames.timepicker
    override def create(params: WidgetParams): Widget = Time(params.id,params.field,params.prop,params.allData)

    override def toUserReadableData(json: Json, field: JSONField, lookup: Future[Seq[JSONLookup]])(implicit ex: ExecutionContext): Future[Json] = toLabel(json,field,DateTimeFormatters.time)
  }

  case class Time(id: ReadableProperty[Option[String]], field: JSONField, data: Property[Json], allData: ReadableProperty[Json], range:Boolean = false) extends DateTimeWidget[LocalTime] {
    override val fieldType = FieldTypes.Time
    override val dateTimeFormatters: DateTimeFormatters[LocalTime] = DateTimeFormatters.time


    override def toJs(obj: LocalTime): js.Date = new js.Date(obj.toString())

  }




}
