package ch.wsl.box.client.views.components.widget

import ch.wsl.box.client.views.components.widget.admin.{AdminConditionWidget, FormParamLayoutWidget, LayoutWidget, QueryBuilderWidget}
import ch.wsl.box.client.views.components.widget.array.{ChoicesWidget, MultiWidget, TwoListWidget}
import ch.wsl.box.client.views.components.widget.boolean.{ButtonBooleanFactory, SelectBooleanWidget}
import ch.wsl.box.client.views.components.widget.child.{EditableTable, ExportWidget, LookupFormWidget, SimpleChildFactory, Spreadsheet, TableChildFactory, TrasparentChild, ViewTable}
import ch.wsl.box.client.views.components.widget.functions.{ExecuteFunctionWidget, FunctionLinkWidget}
import ch.wsl.box.client.views.components.widget.geo.{MapChild, MapPointWidget, OlMapListWidget, OlMapWidget}
import ch.wsl.box.client.views.components.widget.geo.{MapPointWidget, OlMapListWidget, OlMapWidget}
import ch.wsl.box.client.views.components.widget.labels.{HtmlWidget, LinkedFormWidget, LookupLabelWidget, StaticTextWidget, TitleWidget}
import ch.wsl.box.client.views.components.widget.lookup.{ButtonSelectFactory, MultipleLookupWidget, PopupSelectWidget, SelectWidgetFactory}
import ch.wsl.box.client.views.components.widget.range.IntRangeWidget
import ch.wsl.box.client.views.components.widget.utility.{DropdownLangWidget, LangWidget, UUIDWidget}
import ch.wsl.box.model.shared.{JSONField, WidgetsNames}
import scribe.Logging

object WidgetRegistry extends Logging {
  val widgets:Seq[ComponentWidgetFactory] = Seq(

    TitleWidget(1),
    TitleWidget(2),
    TitleWidget(3),
    TitleWidget(4),
    TitleWidget(5),
    StaticTextWidget,
    HtmlWidget,

    HiddenWidget,
    LangWidget,
    UUIDWidget,
    DropdownLangWidget,

    PopupSelectWidget,
    SelectWidgetFactory,
    ButtonSelectFactory,

    LookupLabelWidget,

    InputWidgetFactory.Input,
    InputWidgetFactory.IntegerDecimal2,
    InputWidgetFactory.InputDisabled,
    InputWidgetFactory.TwoLines,
    InputWidgetFactory.TextArea,

    CheckboxWidget,
    TristateWidget,
    SelectBooleanWidget,
    ButtonBooleanFactory,

    DateTimeWidget.Time,
    DateTimeWidget.Date,
    DateTimeWidget.DateTime,
    DateTimeWidget.DateTimeTZ,

    TableChildFactory,
    SimpleChildFactory,
    TrasparentChild,
    EditableTable,
    ViewTable,
    LookupFormWidget,
    LinkedFormWidget,
    Spreadsheet,
    ExportWidget,

    FileSimpleWidgetFactory,

    OlMapWidget,
    OlMapListWidget,
    MapPointWidget,
    MapChild,

    MonacoWidget,
    RichTextEditorWidgetFactory(RichTextEditorWidget.Minimal),
    RichTextEditorWidgetFactory(RichTextEditorWidget.Full),
    RichTextPopup,
    RedactorFactory,

    DynamicWidget,

    ExecuteFunctionWidget,
    FunctionLinkWidget,

    SliderWidget,

    IntRangeWidget,

    RadioWidget,

    ChoicesWidget,
    MultipleLookupWidget,
    TwoListWidget,

    MultiWidget,

    PopupWidget,

    LayoutWidget,
    QueryBuilderWidget,
    FormParamLayoutWidget,
    AdminConditionWidget

  )

  def forName(widgetName:String): ComponentWidgetFactory = widgets.find(_.name == widgetName) match {
    case Some(w) => w
    case None => {
      logger.warn(s"Widget: $widgetName not registred, using default")
      InputWidgetFactory.Input
    }
  }

  def forField(field:JSONField) = field.widget match {
    case Some(value) => forName(value)
    case None => forType(field.`type`)
  }

  @deprecated
  def forType(typ:String):ComponentWidgetFactory = {
    logger.warn("Selecting widget for type is deprecated, specify widget name instead")
    val widgetName = WidgetsNames.defaults.getOrElse(typ,s"no default widget for $typ")
    forName(widgetName)
  }

}
