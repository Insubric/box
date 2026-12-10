package ch.wsl.box.client.styles



import ch.wsl.box.client.services.ClientConf
import ch.wsl.box.client.styles.constants.StyleConstants
import ch.wsl.box.client.styles.constants.StyleConstants.{ChildProperties, Colors}
import ch.wsl.box.client.styles.fonts.{BoxFont, DefaultFont}
import ch.wsl.box.client.styles.utils.{ColorUtils, MediaQueries, StyleUtils}
import scalacss.StyleSheet

import scala.language.postfixOps
import scalacss.internal.{AV, CanIUse, FontFace}
import scalacss.internal.CanIUse.{Agent, boxshadow}
import scalacss.internal.DslBase.ToStyle
import scalacss.internal.LengthUnit.px
import scalacss.internal.mutable.{Register, Settings}
import scalatags.JsDom
import scalatags.generic.Attr

import scala.concurrent.duration.DurationInt


case class StyleConf(colors:Colors, smallCellsSize:Int, childProps: ChildProperties, requiredFontSize:Int, paddingBlocks: Int, mobileBreakpoint:Int)

class GlobalStyleFactory extends BoxStyleFactory {

  override def build(settings:Settings): BoxStyle = {
    val styles = new GlobalStyles(settings,ClientConf.styleConf,DefaultFont)
    styles.loadGlobalStyle()
    styles
  }

  override def font(): BoxFont = DefaultFont
}

class GlobalStyles(settings:Settings,conf:StyleConf,font:BoxFont ) extends StyleSheet.Inline()(settings.cssRegister) with BoxStyle {

  import settings._

  import dsl._

  val inputDefaultWidth = style(
    maxWidth(400.px),
    width(100.%%)
  )

  override val inputHighlight = style(
    borderWidth(0 px,0 px,1 px,0 px),
    borderColor(conf.colors.main),
    backgroundColor(c"#f5f5f5"),
    outlineWidth.`0`
  )

  override val inputInvalid = style(
    borderColor(conf.colors.danger),
    backgroundColor(ColorUtils.RGB.fromHex(conf.colors.dangerColor).withTrasparency(0.3))
  )



  def loadGlobalStyle() = style(

    unsafeRoot(".col, .col-1, .col-10, .col-11, .col-12, .col-2, .col-3, .col-4, .col-5, .col-6, .col-7, .col-8, .col-9, .col-auto, .col-lg, .col-lg-1, .col-lg-10, .col-lg-11, .col-lg-12, .col-lg-2, .col-lg-3, .col-lg-4, .col-lg-5, .col-lg-6, .col-lg-7, .col-lg-8, .col-lg-9, .col-lg-auto, .col-md, .col-md-1, .col-md-10, .col-md-11, .col-md-12, .col-md-2, .col-md-3, .col-md-4, .col-md-5, .col-md-6, .col-md-7, .col-md-8, .col-md-9, .col-md-auto, .col-sm, .col-sm-1, .col-sm-10, .col-sm-11, .col-sm-12, .col-sm-2, .col-sm-3, .col-sm-4, .col-sm-5, .col-sm-6, .col-sm-7, .col-sm-8, .col-sm-9, .col-sm-auto, .col-xl, .col-xl-1, .col-xl-10, .col-xl-11, .col-xl-12, .col-xl-2, .col-xl-3, .col-xl-4, .col-xl-5, .col-xl-6, .col-xl-7, .col-xl-8, .col-xl-9, .col-xl-auto") (
      padding.`0`
    ),

    unsafeRoot(".row")(
      margin.`0`
    ),

    unsafeRoot("b") (
      font.bold
    ),

    unsafeRoot("h4")(
      marginTop(20 px)
    ),

    unsafeRoot(".block-el-0 h4")(
      marginTop.`0`.important
    ),

    unsafeRoot("h5")(
      font.bold,
      fontSize(14 px),
      media.maxWidth(conf.mobileBreakpoint px)( //disable autozoom
        fontSize(16 px)
      )
    ),

    unsafeRoot("body") (
      StyleConstants.defaultFontSize,
      backgroundColor.white,
      font.regular
    ),

    unsafeRoot("html, body") (
      touchAction := "pan-x pan-y"
    ),

    unsafeRoot("h3") (
      marginTop(18 px)
    ),

    unsafeRoot("*:focus")(
      outline.none
    ),

    unsafeRoot("select")(
      inputDefaultWidth,
      media.maxWidth(conf.mobileBreakpoint px)(
        width(100 %%)
      ),
      borderStyle.solid,
      borderWidth(0 px,0 px,1 px,0 px),
      borderRadius.`0`,
      borderColor(Colors.GreySemi),
      height(23 px),
      backgroundColor.transparent,
      font.regular,
      &.focus(
        inputHighlight
      ),
      &.hover(
        inputHighlight
      ),
      &.invalid(
        inputInvalid
      ),
      media.maxWidth(conf.mobileBreakpoint px)( //disable autozoom
        height(26 px),
        fontSize(16 px)
      )
    ),

    unsafeRoot("input")(
      inputDefaultWidth,
      media.maxWidth(conf.mobileBreakpoint px)(
        width(100 %%)
      ),
      borderStyle.solid,
      borderWidth(0 px,0 px,1 px,0 px),
      borderRadius.`0`,
      backgroundColor.white,
      borderColor(Colors.GreySemi),
      height(23 px),
      font.regular,
      paddingLeft(5 px),
      paddingRight(5 px),
      backgroundColor.transparent,
      &.focus(
        inputHighlight
      ),
      &.hover(
        inputHighlight
      ),
      &.invalid(
        inputInvalid
      ),
      media.maxWidth(conf.mobileBreakpoint px)( //disable autozoom
        height(26 px),
        fontSize(16 px)
      )
    ),


    unsafeRoot("label")(
      font.bold
    ),

    unsafeRoot("input[type='checkbox']")(
      width.auto,
      height.auto
    ),

    unsafeRoot("input[type='number']")(
      textAlign.right
    ),

    unsafeRoot(".flatpickr-time input[type='number']")(
      textAlign.center
    ),

    unsafeRoot("input[type='file']")(
      width(100 %%),
      height.auto,
      borderWidth(0 px),
      backgroundColor.transparent
    ),

    unsafeRoot("textarea")(
      width(100 %%),
      maxWidth(800 px),
      borderStyle.solid,
      borderWidth(1 px),
      borderRadius.`0`,
      borderLeft.`0`,
      borderRight.`0`,
      borderTop.`0`,
      backgroundColor.transparent,
      borderColor(Colors.GreySemi),
      resize.vertical,
      overflowY.auto,
      wordWrap.breakWord,
      minHeight(30 px),
      maxHeight(200 px),
      media.maxWidth(conf.mobileBreakpoint px)( //disable autozoom
        fontSize(16 px)
      ),
      transition := "all .1s linear;",
      &.focus(
        inputHighlight
      ),
      &.hover(
        inputHighlight
      ),
    ),


    unsafeRoot("option")(
      direction.ltr
    ),

    unsafeRoot("header")(
      clear.both,
      height(50 px),
      padding(10 px, 20 px, 10 px, 20 px),
      media.minWidth(conf.mobileBreakpoint px)(
        paddingLeft(50 px)
      ),
      lineHeight(29 px),
      border.`0`,
      color(conf.colors.mainText),
      backgroundColor(conf.colors.main),
      fontSize(0.8.rem),
      unsafeChild("ul") (
        display.inline,
        margin(10 px)
      ),
      unsafeChild("li") (
        display.inline,
        margin(10 px)
      ),
      position.sticky,
      zIndex(100),
      boxShadow := "0px 0px 3px #555"
    ),

    unsafeRoot("footer")(
      borderTop(conf.colors.main,5 px,solid),
      backgroundColor.white,
      overflow.hidden,
      fontSize(11 px),
      color.darkgray,
      padding(15 px),
      height(55 px)
    ),

    unsafeRoot(".action") (
      cursor.pointer
    ),

    unsafeRoot(".nav-item") (
      cursor.pointer
    ),

    unsafeRoot(".form-control")( // this controls the datetime input
      paddingTop(1 px),
      paddingBottom(1 px),
      paddingRight(5 px),
      textAlign.left,
      lineHeight(14 px),
      height(21 px),
      borderStyle.solid,
      borderWidth(1 px),
      borderRadius.`0`,
      backgroundColor.white,
      borderColor(Colors.GreySemi)
    ),

    unsafeRoot(".modal") (
      backgroundColor.rgba(0,0,0,0.5),
    ),

    unsafeRoot(".modal-sm") (
      maxWidth(800 px).important
    ),
    unsafeRoot(".modal-lg") (
      maxWidth(90 %%).important,
      media.maxWidth(conf.mobileBreakpoint px)(
        maxWidth(100 %%).important,
      ),
    ),


    unsafeRoot(".rotate-right") (
      transform := "rotate(90deg)"
    ),

    unsafeRoot(".rotate-left") (
      transform := "rotate(-90deg)"
    ),

    unsafeRoot(".container-fluid")(
      padding.`0`
    ),

    unsafeRoot("main")(
      //        media.minWidth(conf.mobileBreakpoint px)(
      //          paddingLeft(50 px),
      //          paddingRight(50 px)
      //        ),
      backgroundColor.white
    ),

    unsafeRoot("a")(
      &.hover(
        textDecorationLine.underline,
        color(conf.colors.mainLink)
      ),
      color(conf.colors.mainLink),
      cursor.pointer,

    ),

    unsafeRoot("main a") (
      media.maxWidth(conf.mobileBreakpoint px)(
        display.inlineBlock,
        margin.vertical(5 px)
      ),
    ),


    unsafeRoot("#box-table table")(
      backgroundColor.white
    ),


    //hide up/down arrow for input
    unsafeRoot("input[type=\"number\"]::-webkit-outer-spin-button,\n  input[type=\"number\"]::-webkit-inner-spin-button")(
      StyleUtils.unsafeProp("-webkit-appearance","none"),
      margin.`0`
    ),

    unsafeRoot("input[type=\"number\"]")(
      StyleUtils.unsafeProp("-moz-appearance","textfield")
    ),


    unsafeRoot(".ql-editor")(
      fontWeight.normal
    ),

    unsafeRoot(".ql-editor p")(
      marginBottom.`0`
    ),

    unsafeRoot (".field")(
      width(100 %%)
    ),

    unsafeRoot(".grid-stack > .grid-stack-item.grid-stack-sub-grid > .grid-stack-item-content") (
      backgroundColor.rgba(0,0,0,0.1),
      marginRight(2.px)
    )


  )

  override val flexDyn = style(
    display.flex,
    flexDirection.column,
    media.minWidth(conf.mobileBreakpoint px)(
      flexDirection.row,
    ),
    alignItems.center,
    alignContent.center
  )

  override val spaceBetween = style(
    flexDyn,
    justifyContent.spaceBetween
  )

  override val topTableContainer = style(
    display.flex,
    flexDirection.column,
    media.minWidth(conf.mobileBreakpoint px)(
      flexDirection.row,
    ),
    justifyContent.spaceBetween,
    alignItems.center,
    alignContent.center,
    boxShadow := "0px 2px 6px #999",
    zIndex(5),
    position.relative
  )

  override val topBarContainer = style()

  override val flexContainer = style(
    display.flex,
    flexDirection.row,
    height(100 %%),
    width(100 %%),

  )

  override val sidebarRightContent = style(
    flex := "1 0 auto",
    width(100 %%),
    transitionDuration(300 millis),
    unsafeExt(_ + ".showSidebar")(
      media.minWidth(conf.mobileBreakpoint px)(
        width :=! "calc(100% - 250px)",
        transitionDuration(300 millis),
      )
    ),
  )

  override val sidebar = style(
    marginLeft(-250 px),
    height :=! "calc(100vh - 250px)",
    overflowX.hidden,
    transitionDuration(300 millis),
    width(250 px),
    paddingRight(80 px),
    unsafeExt(_ + ".showSidebar")(
      marginLeft.`0`,
      paddingRight(30 px),
      transitionDuration(300 millis),
    ),
    unsafeChild("input") (
      width(100 %%),
    ),
    unsafeChild("li") (
      lineHeight(22 px)
    ),
    unsafeChild("ul") (
      marginTop(20 px)
    ),
    media.maxWidth(conf.mobileBreakpoint px)(
      display.none,
    ),

  )



  override val spaceAfter = style(
    display.flex,
    flexDirection.column,
    media.minWidth(conf.mobileBreakpoint px)(
      flexDirection.row,
    ),
    justifyContent.start,
    alignItems.center,
    alignContent.center
  )

  override val navigationBlock = style(
    display.flex,
    flexDirection.row,
    justifyContent.spaceBetween,
    alignItems.center,
    alignContent.center,
    media.maxWidth(conf.mobileBreakpoint px)(
      width(90 %%)
    )
  )

  override val textNoWrap = style(
    whiteSpace.nowrap
  )

  override val dataChanged = style(
    color(conf.colors.danger),
    fontSize(14 px)
  )

  override val formTitle = style(
    fontWeight.bold,
    fontSize(18 px),
    padding(0.75 rem)
  )

  override val formTitleLight = style(
    fontWeight._300,
    fontSize(14 px)
  )

  override val chipLink = style(
    borderColor.gray,
    padding(5 px, 10 px),
    marginLeft(10 px),
    fontSize(10 px),
    backgroundColor(Color("#eee")),
    borderRadius(20 px),
    &.hover(
      color(conf.colors.main),
      backgroundColor(ColorUtils.RGB.fromHex(conf.colors.mainColor).withTrasparency(0.4))
    ),
    media.maxWidth(conf.mobileBreakpoint px)(
      fontSize(15 px)
    )
  )

  override val chipLinkSelected = style(
    color.white.important,
    backgroundColor(conf.colors.main).important
  )


  override val chip = style(
    color(conf.colors.main).important,
    backgroundColor(ColorUtils.RGB.fromHex(conf.colors.mainColor).withTrasparency(0.4)),
    padding(5 px, 10 px),
    marginLeft(10 px),
    fontSize(10 px),
    borderRadius(20 px),
    textNoWrap
  )

  override val checkboxWidget = style(
    float.none.important,
    marginRight(5.px)
  )

  override val jsonMetadataRendered = style(
    unsafeChild("input") (
      float.right
    ),
    unsafeChild("textarea") (
      float.right
    ),
    unsafeChild(".jexcel input") (
      float.none
    )
  )

  override val preformatted = style(
    whiteSpace.preLine
  )

  override val formHeader = style(
    margin(`0`, 10 px)
  )

  override val dateTimePicker = style(
    inputDefaultWidth,
    media.maxWidth(conf.mobileBreakpoint px)(
      width(100 %%)
    ),
    textAlign.right,
    float.right
  )

  override val dateTimePickerFullWidth = style(
    width(100 %%),
    textAlign.right,
    float.right
  )

  override val tableHeaderFixed = style(
    unsafeChild("table")(
      verticalAlign.middle,
      height.fitContent
    ),
    unsafeChild("thead") (
      position.sticky,
      top.`0`,
      backgroundColor.white,
      unsafeChild("td") (
        border.`0`,
        media.maxWidth(conf.mobileBreakpoint px)(
          padding.vertical(5 px)
        )
      )
    )
  )

  override val smallCells = style(
    padding.horizontal(3 px),
    padding.vertical(15 px),
    verticalAlign.middle.important,
    fontSize(conf.smallCellsSize px),
    unsafeRoot("input") (
      media.maxWidth(conf.mobileBreakpoint px)(
        height(22 px),
        fontSize(14 px)
      ),
    ),
    unsafeRoot("p")(
      margin(0 px)
    )
  )

  override val tableCellActions = style(
    height(100 %%),
    minWidth(80 px),
    fontSize(15 px),
    display.flex,
    alignItems.center,
    justifyContent.spaceAround,
    unsafeChild("a.action.primary") (
      &.hover(
        color(conf.colors.main)
      )
    ),
    unsafeChild("a.action.danger") (
      &.hover(
        color(conf.colors.danger)
      )
    ),
    //      unsafeChild("svg") (
    //        transform := "scale(1.5)"
    //      )
  )

  override val rowStyle = style(
    height(100 %%),
    unsafeChild("a.action") (
      color(Color("#ccc")),
      fontSize(11 px)
    ),
    borderLeft(4 px,solid,transparent),

    unsafeExt(_ + ".selected") (
      unsafeChild("a.action") (
        color(Color("#333")),
      ),
      backgroundColor(ColorUtils.RGB.fromHex(conf.colors.mainColor).withTrasparency(0.2))
    ),
    &.hover(
      backgroundColor(rgba(250,248,250,1)),
      borderLeft(4 px,solid,black),
      unsafeChild("a.action") (
        color(Color("#333")),
      ),
      unsafeExt(_ + ".selected") (
        backgroundColor(ColorUtils.RGB.fromHex(conf.colors.mainColor).withTrasparency(0.2))
      ),
    ),
    unsafeExt(_ + "." + StyleConstants.mapHoverClass)(
      backgroundColor(ColorUtils.RGB.fromHex(conf.colors.mainColor).lighten(0.8).color)
    )
  )

  override val tableHeader = style(
    fontSize(14 px),
    media.maxWidth(conf.mobileBreakpoint px)(
      fontSize(12 px),
    ),
    font.bold
  )



  override val numberCells = style(
    textAlign.right,
    paddingRight(3 px)
  )

  override val textCells = style(
    textAlign.left,
    paddingLeft(3 px)
  )

  override val lookupCells = style(
    textAlign.center
  )

  override val dateCells = style(
    textAlign.center
  )

  override val noPadding = style( padding.`0` )
  override val smallBottomMargin = style( marginBottom(5 px) )
  override val mediumBottomMargin = style( marginBottom(15 px) )

  override val subBlock = style(
    padding(conf.paddingBlocks px).important,
    minHeight.`0`
  )

  override val block = style(
    paddingTop.`0`,
    paddingBottom.`0`,
    minHeight.`0`,
    media.maxWidth(conf.mobileBreakpoint px)(
      marginBottom(30 px),
      overflowY.auto
    )
  )

  override val blockTitle = style(
    marginLeft(15 px)
  )

  override val innerBlock = style(
    margin.`0`
  )

  override val withBorder = style(
    borderBottom(conf.childProps.borderSize px,solid, conf.childProps.borderColor),
    paddingBottom(5 px),
    paddingTop(5 px)
  )

  override val removeFlexChild = style(
    borderLeftColor.transparent,
    borderLeftStyle.solid,
    borderLeftWidth(3 px),
    &.hover(
      borderLeftColor(conf.colors.main)
    )
  )

  override val tableView = style()

  override val tableContainer = style(
    paddingLeft(10.px),
    paddingRight(10.px),
    paddingBottom(20.px)
  )

  override val table = style(
    borderColor(Colors.GreySemi),
    borderCollapse.collapse,
    unsafeChild("th") (
      font.bold,
      //borderColor(conf.colors.main),
    ),
    unsafeChild("td") (
      //borderColor(conf.colors.main),
      //borderStyle.solid,
      //borderWidth(1 px),
      paddingLeft(10 px),
      paddingRight(10 px),
      paddingTop(10 px),
      paddingBottom(10 px),
      media.maxWidth(conf.mobileBreakpoint px)(
        verticalAlign.textTop
      ),
    ),
    unsafeChild("label") (
      marginBottom.`0`,
      media.maxWidth(conf.mobileBreakpoint px)(
        width(100 %%),
        justifyContent.spaceEvenly
      ),
    ),
    width(100 %%)
  )

  override val field = style(
    paddingRight(10 px),
    paddingLeft(10 px),
    minHeight.`0`,
    media.maxWidth(conf.mobileBreakpoint px)( //disable autozoom
      paddingTop(10 px)
    )
  )

  override val fieldContainerRead = style(
    noPadding,
    smallBottomMargin,
    display.flex,
    unsafeChild("label")(
      width(250.px),
      flexShrink(0)
    ),
    flexDirection.row,
    media.maxWidth(conf.mobileBreakpoint px)(
      flexDirection.column
    ),
  )

  override def fieldContainerWrite = fieldContainerRead

  override val fieldHighlight = style(
    unsafeExt(_ + ":focus-within")(
      unsafeChild("label")(
        color(conf.colors.main),
      )
    )
  )

  override val removeFieldMargin = style(
    marginRight(-10 px),
    marginLeft(-10 px),
    minHeight.`0`
  )

  override val removeFieldAndBlockMargin = style(
    marginRight((-10-conf.paddingBlocks) px),
    marginLeft((-10-conf.paddingBlocks) px),
    minHeight.`0`
  )

  override val distributionContrainer = style(
    display.flex,
    flexDirection.row,
    flexWrap.wrap,
    justifyContent.center,
    alignItems.center,
    alignContent.spaceAround
  )

  override val distributionChild = style(
    padding(10.px),
    margin(5.px)
  )




  override val notificationArea = style(
    position.fixed,
    top(40 px),
    right(40 px),
    zIndex(2000)
  )

  override val notification = style(
    padding(20 px),
    border(1 px,solid,red),
    backgroundColor.white
  )

  override val headerLogo = style(
    height(40 px),
    maxWidth( 100 %%),
    marginTop(-10 px),
    marginBottom(-5 px),
    marginLeft(0 px),
    marginRight(10 px)
  )

  override val headerTitle = style(
    fontSize(20 px),
    //color.rgba(255,255,255,0.8),
    //text-shadow: 0px 3px 3px #006268, 0 0px 0px #fff, 0px 3px 3px #006268;
  )

  override val linkHeaderFooter = style(
    textDecorationLine.none.important,
    unsafeChild("span") (
      textDecorationLine.none.important,
      &.hover(
        textDecorationLine.none.important,
        color(conf.colors.link)
      )
    ),
    &.hover(
      textDecorationLine.none.important,
      color(conf.colors.link)
    ),
    color(conf.colors.link),
    textTransform.uppercase,
    font.bold,
    cursor.pointer,
    padding.horizontal(2.px)
  )



  override val fullHeightMax = style(
    height :=! "calc(100vh - 201px)",
    media.maxWidth(conf.mobileBreakpoint px)(
      height :=! "calc(100vh - 110px)",
      //paddingBottom(70 px)
    ),
    overflow.auto
  )

  override val fullHeightMaxForm = style(
    height :=! "calc(100vh - 229px)",
    media.maxWidth(conf.mobileBreakpoint px)(
      height :=! "calc(100vh - 110px)",
      //paddingBottom(70 px)
    ),
    overflow.auto
  )

  override val tableWrapper = style(
    addClassName("box-table-wrapper")
  )

  override val fullHeight = style(
    height :=! "calc(100vh - 105px)",
    media.maxWidth(conf.mobileBreakpoint px)(
      height :=! "calc(100vh - 53px)",
      overflow.auto,
    ),
    overflow.auto,
    width(100.%%)
  )

  override val loading = style(
    position.fixed,
    top.`0`,
    left.`0`,
    width(100.%%),
    height(100.%%),
    backgroundColor(rgba(0,0,0,0.5)),
    paddingTop(200 px),
    textAlign.center,
    color.white,
    fontSize(20 px),
    zIndex(9999)
  )

  override val noMargin = style(
    margin.`0`
  )

  override val subform = style(
    marginTop(conf.childProps.marginTopSize px),
    padding(conf.childProps.paddingSize px),
    border(conf.childProps.borderSize px,solid, conf.childProps.borderColor),
    backgroundColor(conf.childProps.backgroundColor),
    overflow.hidden
  )

  override val childTable = style(
    backgroundColor(conf.childProps.backgroundColor),
    border(conf.childProps.borderSize px,solid, conf.childProps.borderColor),
    width(100.%%),
    overflow.hidden
  )

  override val viewTable = style(
    width(100.%%),
    overflow.hidden,
    unsafeChild("thead") {
      backgroundColor(conf.childProps.backgroundColor)
    }
  )

  override val childTableTr = style(
    border(conf.childProps.borderSize px,solid, conf.childProps.borderColor),
    borderBottom.`0`
  )

  override val childTableTd = style(
    fontSize(conf.smallCellsSize px),
    padding(5.px)
  )

  override val childTableHeader = style(
    font.bold
  )

  override val childTableAction = style(
    width(10.px)
  )

  override val childFormTableTr = style(
    borderTop.`0`
  )

  override val childFormTableTd = style(
    StyleConstants.defaultFontSize
  )

  override val boxIconButton = style(
    font.regular,
    whiteSpace.nowrap,
    padding(3 px, 10 px),
    fontSize(16 px),
    margin(3 px, 0 px),
    border(0 px),
    color(conf.colors.mainLink),
    backgroundColor.transparent,
    unsafeChild("svg") (
      transform := "scale(1.5)"
    ),
    &.hover(
      color(white),
      backgroundColor(conf.colors.main)
    ),
    &.attrExists("disabled") (
      backgroundColor(lightgray),
      color(gray),
      borderColor(gray)
    )
  )

  override val boxIconButtonDanger = style(
    font.regular,
    whiteSpace.nowrap,
    padding(7 px, 15 px),
    fontSize(16 px),
    margin(3 px, 0 px),
    border(0 px),
    color(conf.colors.danger),
    backgroundColor.transparent,
    unsafeChild("svg") (
      transform := "scale(1.5)"
    ),
    &.hover(
      color(white),
      backgroundColor(conf.colors.danger)
    ),
    &.attrExists("disabled") (
      backgroundColor(lightgray),
      color(gray),
      borderColor(gray)
    )
  )


  override val boxButton = style(
    font.regular,
    whiteSpace.nowrap,
    height.auto,
    padding(7 px, 15 px),
    fontSize(14 px),
    minWidth(25 px),
    textAlign.center,
    lineHeight(16 px),
    margin(9 px, 5 px, 9 px, 0 px),
    border.`0`,
    color(conf.colors.mainLink),
    backgroundColor(white),
    cursor.pointer,
    &.hover(
      color(white),
      backgroundColor(conf.colors.main),
      opacity(0.5),
    ),
    &.attrExists("disabled") (
      backgroundColor.transparent,
      color(gray),
      cursor.default
      //borderColor(gray)
    )
  )

  override val boxButtonIconMini = style(
    backgroundColor.rgb(250,250,250),
    borderWidth(1 px),
    borderStyle.solid,
    borderColor.rgb(200,200,200),
    borderRadius(50 px),
    width(20 px),
    height(20 px),
    marginTop(-43 px),
    marginRight(-10 px),
    unsafeChild("svg")(
      width(13 px),
      marginTop(-9 px),
      marginLeft(-3 px)
    ),
    &.hover(
      borderColor(conf.colors.danger),
      color(conf.colors.danger),
      backgroundColor(ColorUtils.RGB.fromHex(conf.colors.dangerColor).withTrasparency(0.3))
    )
  )

  override val boxNavigationLabel = style(
    textAlign.center,
    lineHeight(26 px),
    fontSize(12 px)
  )

  override val spacedList = style(
    unsafeChild("li") (
      marginTop(10 px),
      marginBottom(10 px)
    )
  )

  override val validationInput = style(
    margin.`0`,
    padding.`0`,
    border.`0`,
    float.left,
    minHeight.`0`,
    minWidth.`0`,
    width(1 px),
    height(1 px),
  )


  override val boxButtonImportant = style(
    font.regular,
    whiteSpace.nowrap,
    height.auto,
    padding(7 px, 15 px),
    fontSize(14 px),
    lineHeight(16 px),
    margin(9 px, 5 px, 9 px, 0 px),
    border.`0`,
    boxShadow := "0px 0px 2px #555",
    backgroundColor(conf.colors.main),
    color(conf.colors.mainText),
    &.hover(
      backgroundColor.white,
      color(conf.colors.mainLink),
      borderColor(conf.colors.mainLink),
      boxShadow := "0px 0px 5px #555"
    )
  )

  override val boxButtonDanger = style(
    font.regular,
    whiteSpace.nowrap,
    height.auto,
    padding(7 px, 15 px),
    fontSize(14 px),
    lineHeight(16 px),
    margin(9 px, 5 px, 9 px, 0 px),
    border.`0`,
    boxShadow := "0px 0px 2px #555",
    backgroundColor(conf.colors.danger),
    color.white,
    &.hover(
      backgroundColor.white,
      color(conf.colors.danger)
    )
  )

  override val popupButton = style(
    inputDefaultWidth,
    media.maxWidth(conf.mobileBreakpoint px)(
      width(100 %%)
    ),
    borderStyle.solid,
    borderWidth(0 px,0 px,1 px,0 px),
    borderRadius.`0`,
    borderColor(Colors.GreySemi),
    minHeight(23 px),
    backgroundColor.transparent,
    cursor.pointer,
    &.focus(
      inputHighlight
    ),
    &.hover(
      inputHighlight
    )
  )

  override val popupEntiresList = style(
    overflowY.auto,
    maxHeight(70.vh)
  )
  override val popupEntiresItem = style(
    display.flex,
    justifyContent.spaceBetween,
    marginBottom(10 px)
  )

  override val fullWidth = style(
    width(100 %%).important
  )

  override val filterFieldWidth = style(
    width(100 %%),
    maxWidth(400 px)
  )

  override val maxFullWidth = style(
    maxWidth(100 %%).important
  )

  override val filterTableSelect = style(
    border.`0`,
    media.maxWidth(conf.mobileBreakpoint px)(
      height(20 px),
      fontSize(11 px)
    ),
  )



  override val imageThumb = style(
    height.auto,
    maxWidth(100 %%)
  )

  override val noBullet = style(
    listStyleType := "none",
    paddingLeft.`0`,
    fontSize(12 px)
  )

  val navigationArea = style(
    paddingLeft(20 px),
    paddingRight(20 px),
    paddingTop(5 px),
    paddingBottom(5 px)
  )

  val navigatorArea = style(
    width(260 px),
    textAlign.right
  )

  val noMobile = style(
    media.maxWidth(conf.mobileBreakpoint px)(
      display.none
    )
  )

  val showFooterActionOnMobile = style(
    unsafeChild("#footerActions")(
      display.block.important
    )
  )

  val mobileOnly = style(
    display.none,
    media.maxWidth(conf.mobileBreakpoint px)(
      display.block
    )
  )

  val mobileFooter = style(
    media.maxWidth(conf.mobileBreakpoint px)(
      unsafeChild("button")(
        (width :=! "calc(100vw - 20px)").important,
        height(35 px).important
      )
    )
  )

  val floatingButton = style(
    boxShadow := "0px 0px 2px #555",
    backgroundColor(conf.colors.main),
    color(conf.colors.mainText),
    borderRadius(50 px),
    position.fixed,
    height(50 px),
    width(50 px),
    border.`0`,
    fontSize(20 px),
    zIndex(5)
  )

  val bottomLeftButton = style(
    floatingButton,
    left(30 px),
    bottom(30 px)
  )

  val mobileBoxAction = style(
    mobileOnly,
    floatingButton,
    right(20 px),
    bottom(20 px)
  )

  val adminFormEditAction = style(
    color(conf.colors.main),
    backgroundColor.transparent,
    opacity(0.6),
    &.hover(
      backgroundColor(conf.colors.main),
      color(conf.colors.mainText),
      opacity(1),
    ),
    borderRadius(50 px),
    position.absolute,
    right(10 px),
    marginTop(-35 px),
    height(30 px),
    width(30 px),
    border.`0`,
    fontSize(15 px),
    zIndex(5)
  )

  val showHide = style(
    overflow.hidden,
    opacity(0),
    transition := "opacity 200ms ease-in-out",
    unsafeExt(_ + ".hide") (
      display.none,
      transition := "opacity 0ms",
    ),
    unsafeExt(_ + ".show") (
      opacity(1),
      transition := "opacity 200ms ease-in-out",
    ),
    unsafeExt(_ + ".close") (
      display.none
    )
  )

  val mobileBoxActionPanel = style(
    boxShadow := "0px 0px 2px #555",
    backgroundColor(conf.colors.main),
    color(conf.colors.mainText),
    position.fixed,
    left(0 px),
    bottom(0 px),
    height.auto,
    width(100 %%),
    border.`0`,
    fontSize(20 px),
    zIndex(21),
    padding(20 px),
    unsafeChild("button") (
      backgroundColor(conf.colors.main).important,
      color(conf.colors.mainText).important,
      textTransform.uppercase
    )
  )

  val mobileMenu = style(
    position.absolute,
    padding(10 px),
    top(49 px),
    left.`0`,
    width(100 %%),
    backgroundColor(conf.colors.main),
    zIndex(10),
    textAlign.right,
    unsafeChild("div") (
      margin.vertical(10 px)
    ),
    unsafeChild("a") (
      fontSize(18 px),
      color(conf.colors.link)
    ),
    unsafeChild("hr") (
      marginTop(2 rem),
      border.`0`
    ),
    boxShadow := "0px 4px 4px #bbb"
  )

  val hrThin = style(
    marginTop(15 px),
    marginBottom(10 px),
    border.`0`
  )

  val labelRequired = style(
    font.bold
  )

  val notNullable = style(
//    borderColor(StyleConstants.Colors.orange),
//    borderStyle.solid,
//    borderWidth(2 px)
  )

  val smallLabelRequired = style(
    fontSize(conf.requiredFontSize.px),
    color(conf.colors.danger)
  )

  val labelNonRequred = style(
    font.bold
  )

  val rangeEditor = style(
    inputDefaultWidth,
    media.maxWidth(conf.mobileBreakpoint px)(
      width(100 %%)
    )
  )

  val editor = style(
    inputDefaultWidth,
    maxWidth(100 vw),
    media.maxWidth(conf.mobileBreakpoint px)(
      width(100 %%)
    ),
    float.right,
    borderStyle.solid,
    borderWidth(1 px),
    borderRadius.`0`,
    borderColor(Colors.GreySemi),
    marginBottom(10 px)
  )

  val controlButtons = style(
    display.flex,
    flexWrap.wrap,
    alignItems.center,
    width(100.%%),
    backgroundColor(Colors.GreyExtra),
    unsafeRoot("svg") (
      marginTop(-2.px)
    ),
  )

  val controlButtonsBottom = style(
    borderBottomStyle.solid,
    borderBottomWidth(1 px),
    borderBottomColor(conf.colors.main)
  )

  val controlInputs = style(
    display.flex,
    flexWrap.wrap,
    alignItems.center,
    width(100.%%),
    backgroundColor(Colors.GreyExtra),
    unsafeChild("input") (
      margin.horizontal(5 px),
      width.auto,
      flexGrow(1),
      alignItems.center
    ),
    unsafeChild("select") (
      margin.horizontal(5 px),
      flexGrow(1),
      alignItems.center
    ),
  )

  def mapPopup = style(
    fontSize(80 %%),
    position.absolute,
    top(10 px),
    left.`0`,
    width := "calc(100% - 140px)",
    maxWidth(500 px),
    backgroundColor.white,
    marginLeft(50 px),
    marginRight(80 px),
    padding(10 px),
    boxShadow := "0px 2px 3px #999",
    noMobile,
    unsafeChild("label")(
      margin.`0`,
      width(150 px)
    ),
    zIndex(10),

  )

  val mapDispatch = style(
    fontSize(80 %%),
    padding.vertical(5 px),
    padding.horizontal(10 px),
    backgroundColor.white,
    marginLeft(5 px),
    marginTop(5 px),
    unsafeChild("ul") (
      paddingLeft.`0`,
      marginBottom.`0`
    ),
    unsafeChild("li") (
      listStyle := "none",
      padding(5 px),
      &.hover(
        color.white,
        backgroundColor(conf.colors.main)
      ),
    ),
    boxShadow := "0px 2px 3px #999"
  )

  val mapSearch = style(
    display.flex,
    backgroundColor(Colors.GreyExtra),
    unsafeChild("input") (
      width(100.%%),
      margin(5 px),
      backgroundColor.white
    ),
    height(33 px),
    marginBottom(-33 px),
    zIndex(2),
    position.relative
  )

  val mapInfo = style(
    color(Colors.Grey),
    padding.horizontal(10 px),
    padding.vertical(5 px),
    backgroundColor(Colors.GreyExtra),
  )

  val mapInfoChild = style(
    display.flex,
    unsafeChild("input") (
      width(100.%%),
      margin(5 px),
      backgroundColor.white
    )
  )

  val mapGeomAction = style(
    display.flex,
    flexDirection.column
  )

  val mapButton = style(
    color(conf.colors.main),
    backgroundColor(Colors.GreyExtra),
    padding(5 px,10 px),
    border.`0`,
    unsafeExt(_ + ".active")(
      backgroundColor(conf.colors.main),
      color(conf.colors.mainText)
    ),
    &.attrExists("disabled") (
      color(gray),
      backgroundColor(Colors.GreyExtra),
    )
  )

  val mapLayerSelect = style(
    marginLeft(10 px),
    backgroundColor.transparent,
    &.hover(
      backgroundColor.transparent
    ),
    &.focus(
      backgroundColor.transparent
    ),
    unsafeChild("option") (
      color.black
    )
  )

  val mapLayerSelectFullscreen = style(
    position.absolute,
    right.`0`,
    bottom(36 px),
    backgroundColor.rgba(255,255,255,0.8),
    padding.horizontal(10 px),
    padding.vertical(5 px),
    unsafeChild("select") {
      width(90 %%)
    },
    zIndex(1),
    fontSize(11 px),
    lineHeight(22 px),
    media.maxWidth(conf.mobileBreakpoint px)(
      bottom(100 px)
    )
  )

  val mapFullscreen = style(
    position.fixed,
    top(50 px),
    left.`0`,
    width(100 %%),
    backgroundColor.white,
    zIndex(10),
    height :=! "calc(100vh - 105px)"
  )


  override val mapTable = style(
    height :=! "calc(100vh - 201px)",
    media.maxWidth(conf.mobileBreakpoint px)(
      height :=! "calc(100vh - 50px)",
    ),
    position.sticky,
    top.`0`
  )


  val simpleInputBottomBorder = style(
    margin.`0`,
    padding.`0`,
    width(100.%%),
    height(100.%%),
    float.none.important,
  )

  val simpleInput = style(
    margin.`0`,
    padding.`0`,
    width(100.%%),
    height(100.%%),
    float.none.important,
    borderWidth(0 px,0 px,1 px,0 px)
  )

  val simpleCheckbox = style(
    width(13 px),
    height(13 px),
    float.none.important,
    borderWidth.`0`,
    border.`0`,
    margin.auto,
    display.flex,
    alignSelf.center
  )

  val centredContent = style(
    maxWidth(900.px),
    marginTop(20 px),
    marginLeft.auto,
    marginTop(20 px),
    marginRight.auto,
  )


  val margin0Auto = style(
    margin(`0`,auto)
  )


  val tristateCheckBox = style(
    backgroundColor(c"#fff"),
    borderStyle.solid,
    borderWidth(1 px),
    borderColor(Colors.GreySemi),
    cursor.pointer,
    display.inlineBlock,
    height(20 px),
    width(20 px),
    marginLeft(10 px),
    textAlign.center,
    verticalAlign.middle,
    unsafeChild("svg")(
      marginTop(-4 px),
      svgStroke(c"#fff")
    ),
    &.focus(
      borderColor(conf.colors.main).important
    )
  )

  val tristatePositive = style(
    backgroundColor(c"#4aca65"),
    borderColor(c"#43b45b")
  )

  val tristateNegative = style(
    backgroundColor(c"#dc4e4e"),
    borderColor(c"#c74545")
  )

  val inputRightLabel = style(
    padding.horizontal(10 px),
    textAlign.right
  )

  val childAddButton = style(
    lineHeight(40 px),
    paddingLeft(10 px),
    fontSize(14 px),
    display.inlineBlock,
    unsafeChild("svg")(
      color(conf.colors.main),
      height(20 px),
      width(20 px),
      marginRight(5 px)
    )
  )

  val twoListContainer = style(
    backgroundColor(Colors.GreyExtra),
    padding(10 px),
    margin(5 px),
    overflow.auto,
    maxHeight(500 px)
  )

  val twoListLeft = style(
    unsafeChild(".right") (
      display.none
    )
  )

  val twoListRight = style(
    unsafeChild(".left") (
      display.none
    )
  )

  val twoListElement = style(
    lineHeight(31 px),
    border.solid,
    borderColor(conf.colors.main),
    borderWidth(2 px),
    borderRadius(5 px),
    textAlign.center,
    fontWeight.bold
  )

  val twoListButton = style(
    lineHeight(21 px),
    padding(3 px,10 px, 7 px,15 px),
    fontSize(14 px),
    display.inlineBlock,
    border.`0`,
    color(conf.colors.main),
    &.hover(
      backgroundColor(conf.colors.main),
      color.white
    )
  )

  val childAddButtonBoxed = style(
    width(100 %%),
    border(conf.childProps.borderSize px,solid, conf.childProps.borderColor),
    backgroundColor(conf.childProps.backgroundColor),
    marginBottom(20 px)
  )

  val childRemoveButton = style(
    lineHeight(32 px),
    fontSize(14 px),
    unsafeChild("svg")(
      color(conf.colors.danger),
      height(20 px),
      width(20 px),
      marginRight(5 px)
    )
  )

  val childMoveButton = style(
    lineHeight(32 px),
    fontSize(18 px),
    unsafeChild("svg")(
      color(conf.colors.main),
      height(20 px),
      width(20 px),
      marginRight(5 px)
    )
  )

  val childDuplicateButton = style(
    lineHeight(32 px),
    fontSize(14 px),
    unsafeChild("svg")(
      color(conf.colors.main),
      height(20 px),
      width(20 px),
      marginRight(5 px)
    )
  )

  val dropFileZone = style(
    minHeight(50 px),
    width(100 %%),
    borderColor(Colors.Trasparent),
    borderStyle.solid,
    borderWidth(1 px),
    &.hover(
      borderStyle.dashed,
      borderColor(Colors.Grey),
      borderWidth(1 px),
    ),
    display.flex,
    flexDirection.column,
    justifyContent.center,
    alignItems.center,
    margin.vertical(10 px),
    unsafeChild("p")(
      color(Colors.Grey),
      fontSize(11 px),
      font.bold
    )
  )

  val dropFileZoneDropping = style(
    borderColor(conf.colors.main),
    backgroundColor.rgba(0,0,0,0.3),
    unsafeChild("p")(
      color(conf.colors.main)
    )
  )

  val sidebarButton = style(
    position.fixed,
    top(5 px),
    left(5 px),
    zIndex(101),
    media.maxWidth(conf.mobileBreakpoint px)(
      display.none
    )

  )

  val editableTableEditButton = style(
    fontSize(12 px),
    marginLeft(2 px),
    unsafeChild("svg") (
      color.gray,
    ),
    &.hover(
      unsafeChild("svg") (
        color(conf.colors.main)
      )
    )
  )

  val editableTableMulti = style(
    minHeight(20 px),
    padding.`0`
  )

  val xyButtonOnTable = style(
    media.maxWidth(conf.mobileBreakpoint px)(
      width(100.px)
    )
  )

  val queryBuilderContainer = style(
    unsafeChild("input")(
      float.none,
      width(200 px)
    ),
    unsafeChild("select")(
      float.none,
      width(200 px)
    )

  )

  val adminConditionBlock = style(
    margin(20 px),
    display.flex,
    justifyContent.spaceBetween,
    alignItems.center,
    unsafeChild("select")(
      width(300 px)
    ),
    unsafeChild("input")(
      width(300 px)
    )
  )

  val adminCreateForm = style(
    display.flex,
    width(400 px),
    justifyContent.spaceBetween,
    alignItems.baseline,
    unsafeChild("select")(
      width(300 px)
    )
  )

  val thOver = style(
    outlineStyle.dashed,
    outlineWidth(1 px),
    outlineOffset(-1 px),
    outlineColor.lightgray,
    backgroundColor.rgba(0,0,0,0.1)
  )

  val error = style(
    font.bold,
    backgroundColor.rgba(255,0,0,0.3),
    color.red
  )

  val iconBig = style(
    unsafeChild("svg")(
      width(30 px),
      height(30 px),
      margin(15 px)
    )
  )

  override val filterDynBar = style(
    display.flex,
    alignItems.center,
    media.maxWidth(conf.mobileBreakpoint px)(
      justifyContent.spaceAround
    ),
    alignItems.flexStart

  )

  override val filterDynBarWrapper = style(
    display.flex,
    alignItems.baseline,
  )

  override val filterDynBarButtons = style(
    noMobile,
    padding(5 px)
  )

  override val filterBlockTitle = style(
    fontWeight.bold,
    marginLeft(15 px)
  )


  override val tableTitle = style()
  override val tableMainActions = style(
    noMobile
  )
  override val tableSearchBar = style(
    display.flex,
    alignContent.center
  )
  //
//    val mapPopup = style(
//      border.solid,
//      borderColor(conf.colors.main),
//      backgroundColor.white,
//      padding(10 px)
//    )
//

//  val fixedHeader = style(
//    unsafeRoot("tbody")(
////    display.block,
//    overflow.auto,
//      maxHeight :=! "calc(100vh - 330px)",
////    height(200 px),
////    width(100 %%)
//  ),
//    unsafeRoot("thead")(
////    display.block
//  )
//  )


}
