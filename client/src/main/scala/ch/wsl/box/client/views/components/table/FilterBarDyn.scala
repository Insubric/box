package ch.wsl.box.client.views.components.table

import ch.wsl.box.client.services.{BrowserConsole, ClientConf, Labels}
import ch.wsl.box.client.styles.Icons
import ch.wsl.box.client.views.components.widget.WidgetRegistry
import ch.wsl.box.client.views.components.{ModalDef, ModalStack}
import ch.wsl.box.model.shared.{Filter, JSONField, JSONLookups, JSONMetadata, JSONQueryFilter, JSONSort, Sort}
import ch.wsl.box.shared.utils.JSONUtils
import ch.wsl.box.shared.utils.JSONUtils.EnhancedJson
import org.scalajs.dom.{Event, HTMLElement, MutationObserver, MutationObserverInit, Node, document}
import io.udash._
import io.udash.bindings.modifiers.Binding
import io.udash.bootstrap.utils.BootstrapStyles

import java.util.UUID
import scala.concurrent.Future


class FilterBarDyn(val filters:Property[Seq[JSONQueryFilter]],sorts:Property[Seq[JSONSort]], val lookups:ReadableProperty[Seq[JSONLookups]]) extends FilterBar {

  import io.udash.css.CssView._
  import scalacss.ScalatagsCss._
  import scalatags.JsDom.all._


  val modalId = UUID.randomUUID()


  def sortPopup(columns: Seq[JSONField],existing:Option[JSONSort] = None):ModalDef = {
    val sortProp = Property(existing.getOrElse(JSONSort(columns.head.name,Sort.ASC)))
    val sortDirection = sortProp.bitransform(_.order)(x => sortProp.get.copy(order = x))
    val sortField = sortProp.bitransform(x => columns.find(_.name == x.column).get)(x => sortProp.get.copy(column = x.name))

    ModalDef(
      modalId,
      headerFactory = None,
      bodyFactory = Some(n => {
        div(
          display.flex,alignItems.center,justifyContent.spaceAround,flexDirection.column,height := 200.px,
          Select(sortField,columns.sortBy(_.title).toSeqProperty)(_.title),
          // TODO
          Select(sortDirection, SeqProperty(Seq(Sort.ASC,Sort.DESC)))(x => x.toUpperCase),
        ).render
      }),
      footerFactory = Some(_ => {
        div(
          button(onclick :+= ((e: Event) => {
            ModalStack.mainStack.pop(modalId)
            e.preventDefault()
          }), Labels.popup.close, ClientConf.style.boxButton),
          button(onclick :+= ((e: Event) => {
            ModalStack.mainStack.pop(modalId)

            val newSort = existing  match {
              case Some(value) => sorts.get.map(s => if(s == value) sortProp.get else s)
              case None => sorts.get.filterNot(_.column == sortProp.get.column) ++ Seq(sortProp.get)
            }

            sorts.set(newSort)

            e.preventDefault()
          }), Labels.popup.sort, ClientConf.style.boxButtonImportant),
          existing.map{ ex =>
            button(onclick :+= ((e: Event) => {
              ModalStack.mainStack.pop(modalId)
              sorts.set(sorts.get.filterNot(_.column == ex.column))
              e.preventDefault()
            }), Labels.popup.remove, ClientConf.style.boxButtonDanger)
          }

        ).render
      }),
      size = Some(BootstrapStyles.Size.Small),
      onClose = None,
      onOpen = None
    )
  }
  def filterPopup(columns: Seq[JSONField],existing:Option[JSONQueryFilter] = None):ModalDef = {
    val filterProp:Property[JSONQueryFilter] = Property(existing.getOrElse(JSONQueryFilter(columns.head.name,None,None,None)))
    val _filterField = filterProp.bitransform(x => columns.find(_.name == x.column).get)(x => filterProp.get.copy(column = x.name))


    ModalDef(
      modalId,
      headerFactory = None,
      bodyFactory = Some(n => {

        div(
          n(produce(_filterField){ f =>

            val filterValue: Property[String] = filterProp.bitransform[String](_.value.getOrElse(""))(x => { if(x.isEmpty) filterProp.get.copy(value = None) else filterProp.get.copy(value = Some(x)) })

            val operator: Property[String] = filterProp.bitransform(_.operator.getOrElse(""))(value => filterProp.get.copy(operator = Some(value)))

            div(
              display.flex,alignItems.center,justifyContent.spaceAround,flexDirection.column,height := 200.px,
              Select(_filterField,columns.sortBy(_.title).toSeqProperty)(_.title),
              filterOptions(f, operator)(ClientConf.style.fullWidth).render,
              n(produceWithNested(operator) { (op, nested) =>
                filterField(filterValue, f, op, nested)(ClientConf.style.fullWidth)
              })
            ).render
          })
        ).render

      }),
      footerFactory = Some(_ => {
        div(
          button(onclick :+= ((e: Event) => {
            ModalStack.mainStack.pop(modalId)
            e.preventDefault()
          }), Labels.popup.close, ClientConf.style.boxButton),
          button(onclick :+= ((e: Event) => {
            ModalStack.mainStack.pop(modalId)

            val newFilter = existing  match {
              case Some(value) => filters.get.map(s => if(s == value) filterProp.get else s)
              case None => filters.get.filterNot(_.column == filterProp.get.column) ++ Seq(filterProp.get)
            }

            filters.set(newFilter)

            e.preventDefault()
          }), Labels.popup.filter, ClientConf.style.boxButtonImportant),
          existing.map{ ex =>
            button(onclick :+= ((e: Event) => {
              ModalStack.mainStack.pop(modalId)
              filters.set(filters.get.filterNot(_.column == ex.column))
              e.preventDefault()
            }), Labels.popup.remove, ClientConf.style.boxButtonDanger)
          }

        ).render
      }),
      size = Some(BootstrapStyles.Size.Small),
      onClose = None,
      onOpen = None
    )
  }

  import ch.wsl.box.client.Context.Implicits._


  override def render(columns: ReadableProperty[Seq[JSONField]], metadata: JSONMetadata,nested:Binding.NestedInterceptor): HTMLElement = {

    div( ClientConf.style.filterDynBar,
      //div(pre(bind(fieldQueries.transform(_.map(x => s"Field: ${x.field.name}, ${x.filterValue} , Sort: ${x.sort} ${x.sortOrder}").mkString("\n"))))),
      div(ClientConf.style.flexDyn,
        div(display.flex,alignItems.center,
          div(ClientConf.style.filterBlockTitle,Icons.filter,Labels.filter.title),
          button(Icons.plus,ClientConf.style.boxButton,onclick :+= ((e:Event) => {
            ModalStack.mainStack.push(filterPopup(columns.get,None))
          }))
        ),

        nested(produce(filters)( _.map{ filter =>

          val label = Property("")

          val field = columns.get.find(_.name == filter.column )
          val name = field.map(_.title).getOrElse(filter.column)
          val lookupLabels = lookups.transform(_.filter(_.fieldName == filter.column))
          println(lookupLabels)
          val operator = filter.operator.getOrElse("=")
          val operatorLabel = Labels.all.getOrElse(s"filter.operator.$operator",operator)
          lookupLabels.listen({ ll =>
            println(ll)
            for{
              v <- filter.value
              f <- field
              js <- JSONUtils.toJs(v,f)
            } yield WidgetRegistry.forField(f).toUserReadableData(js,f,Future.successful(ll.flatMap(_.lookups))).foreach{ l =>
              BrowserConsole.log(l)
                label.set(s"$name $operatorLabel ${l.string}")
              }

          },true)





          a(ClientConf.style.chipLink,nested(bind(label)), onclick :+= ((e:Event) => ModalStack.mainStack.push(filterPopup(columns.get,Some(filter))))).render
        }))
      ),

      div(ClientConf.style.flexDyn,
        div(display.flex,alignItems.center,
          div(Icons.asc,Labels.sort.title,ClientConf.style.filterBlockTitle),
          button(Icons.plus,ClientConf.style.boxButton,onclick :+= ((e:Event) => {
            ModalStack.mainStack.push(sortPopup(columns.get))
          }))
        ),
        nested(produce(sorts)( _.map{ sort =>
          val name = columns.get.find(_.name == sort.column ).map(_.title).getOrElse(sort.column)
          a(ClientConf.style.chipLink,sort.asString(name), onclick :+= ((e:Event) => ModalStack.mainStack.push(sortPopup(columns.get,Some(sort))))).render
        }))
      )

    ).render
  }
}
