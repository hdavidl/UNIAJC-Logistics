from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.section import WD_SECTION
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ROOT = Path(r"C:\Users\USER\OneDrive\Desktop\AF3")
OUT = ROOT / "Informe_Parcial_3.docx"
IMG = {
    "classes": Path(r"C:\Users\USER\Downloads\diagrama de clases.png"),
    "sequence": Path(r"C:\Users\USER\Downloads\diagrama de secuencia.png"),
    "demo": Path(r"C:\Users\USER\AppData\Local\Temp\codex-clipboard-e26724a0-61f9-4e78-81f8-f71aba798371.png"),
    "tests": Path(r"C:\Users\USER\AppData\Local\Temp\codex-clipboard-9b06790e-5d29-4a0e-9305-a7ef8254ce8c.png"),
}

BLACK = RGBColor(0, 0, 0)
FONT = "Arial"

def set_run(run, size=11, bold=False, italic=False):
    run.font.name = FONT
    run._element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    run.font.color.rgb = BLACK
    return run

def set_cell_text(cell, text, bold=False, size=11):
    cell.text = ""
    p = cell.paragraphs[0]
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.space_before = Pt(2)
    set_run(p.add_run(text), size=size, bold=bold)
    cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER

def set_cell_shading(cell, fill="EAEAEA"):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)

def set_table_borders(table):
    tbl_pr = table._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        element = OxmlElement(f"w:{edge}")
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "5")
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), "808080")
        borders.append(element)
    tbl_pr.append(borders)

def add_heading(doc, text, level=1):
    p = doc.add_paragraph(style=f"Heading {level}")
    p.paragraph_format.keep_with_next = True
    p.paragraph_format.space_before = Pt(8 if level == 1 else 5)
    p.paragraph_format.space_after = Pt(5)
    set_run(p.add_run(text), size=14, bold=True)
    return p

def add_body(doc, text, bold_lead=None):
    p = doc.add_paragraph(style="Normal")
    p.paragraph_format.space_after = Pt(5)
    p.paragraph_format.line_spacing = 1.08
    if bold_lead and text.startswith(bold_lead):
        set_run(p.add_run(bold_lead), bold=True)
        set_run(p.add_run(text[len(bold_lead):]))
    else:
        set_run(p.add_run(text))
    return p

def add_bullet(doc, text):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.left_indent = Inches(0.25)
    p.paragraph_format.first_line_indent = Inches(-0.15)
    p.paragraph_format.space_after = Pt(2)
    set_run(p.add_run(text))
    return p

def add_figure(doc, path, width, caption, alt):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(2)
    run = p.add_run()
    shape = run.add_picture(str(path), width=Inches(width))
    shape._inline.docPr.set("descr", alt)
    cp = doc.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cp.paragraph_format.space_after = Pt(6)
    set_run(cp.add_run(caption), size=11, italic=True)

def add_page_number(section):
    p = section.footer.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("Página ")
    set_run(r, size=11)
    fld = OxmlElement("w:fldSimple")
    fld.set(qn("w:instr"), "PAGE")
    p._p.append(fld)
    for run in p.runs:
        set_run(run, size=11)

doc = Document()
section = doc.sections[0]
section.page_width = Inches(8.5)
section.page_height = Inches(11)
section.top_margin = Inches(0.72)
section.bottom_margin = Inches(0.72)
section.left_margin = Inches(0.8)
section.right_margin = Inches(0.8)
add_page_number(section)

styles = doc.styles
normal = styles["Normal"]
normal.font.name = FONT
normal._element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
normal.font.size = Pt(11)
normal.font.color.rgb = BLACK
normal.paragraph_format.space_after = Pt(5)
normal.paragraph_format.line_spacing = 1.08
for style_name in ("Title", "Subtitle", "Heading 1", "Heading 2", "List Bullet", "List Number", "Caption"):
    style = styles[style_name]
    style.font.name = FONT
    style._element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
    style.font.color.rgb = BLACK
    style.font.size = Pt(11 if style_name not in ("Heading 1", "Heading 2", "Title") else 14)
    if style_name in ("Heading 1", "Heading 2", "Title"):
        style.font.bold = True

doc.core_properties.title = "Parcial 3 - Patrones de comportamiento"
doc.core_properties.subject = "Arquitectura de procesamiento de pedidos UNIAJC Logistics"
doc.core_properties.author = "Holman David Arrahondo Ortiz"

# Portada basada en la referencia enviada.
for _ in range(3):
    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(14)
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_run(p.add_run("Parcial 3"), size=14, bold=True)
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(14)
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(26)
set_run(p.add_run("Ingeniería de software II"), size=14, bold=True)
for _ in range(2):
    doc.add_paragraph()
for label, value in (("NOMBRE", "Holman David Arrahondo Ortiz"), ("DOCENTE", "Jhon Haide Cano Beltran")):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(2)
    set_run(p.add_run(label), size=14, bold=True)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(24)
    set_run(p.add_run(value), size=14)
for text in ("Ingeniería en Sistemas", "Universidad Antonio José Camacho", "3 de noviembre de 2026"):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(2)
    set_run(p.add_run(text), size=14, bold=True)

doc.add_page_break()
add_heading(doc, "Introducción")
add_body(doc, "UNIAJC Logistics requiere un prototipo para procesar pedidos de comercio electrónico sin concentrar las reglas del negocio en condicionales rígidos. El proyecto organiza la validación, los estados del pedido, el cálculo del envío y las notificaciones mediante patrones de diseño de comportamiento.")
add_body(doc, "La aplicación permite ingresar pedidos por consola, validar sus datos y recorrer el flujo desde el pago hasta la entrega. También incorpora comandos reversibles para cambios administrativos y una batería de comprobaciones automatizadas que se puede ejecutar con Java, sin instalar Maven ni bibliotecas externas.")

add_heading(doc, "Objetivo general")
add_body(doc, "Diseñar e implementar un prototipo funcional de procesamiento de pedidos en Java que integre patrones de comportamiento para validar pedidos, administrar su ciclo de vida, calcular envíos y comunicar cambios de estado.")

add_heading(doc, "Objetivos específicos")
for text in (
    "Encadenar validaciones de inventario, fraude y cobertura logística, registrando el motivo del primer rechazo.",
    "Representar el ciclo de vida del pedido con transiciones permitidas y bloquear operaciones inválidas.",
    "Calcular el costo del envío mediante estrategias intercambiables y notificar las transiciones a suscriptores independientes.",
    "Implementar comandos administrativos reversibles y comprobar el comportamiento con pruebas automatizadas.",
):
    add_bullet(doc, text)

add_heading(doc, "Alcance y reglas principales")
add_body(doc, "El prototipo acepta varios productos por pedido. En la demo, el usuario ingresa el inventario disponible y el sistema comprueba la cobertura para Bogotá, Cali, Medellín y Barranquilla. Si todas las validaciones pasan, el pedido avanza automáticamente por Pagado, En preparación, Enviado y Entregado.")
add_body(doc, "Las reglas que varían según el estado o el tipo de envío se delegan a objetos de estado y estrategias. No se usan cadenas if/else ni switch para seleccionar esos comportamientos.")

add_heading(doc, "Patrones aplicados")
pattern_rows = [
    ("Chain of Responsibility", "OrderValidator y sus validadores concretos", "Ejecuta inventario, fraude y cobertura en secuencia; se detiene al encontrar un rechazo."),
    ("State", "OrderState y estados internos de OrderStates", "Permite solo las transiciones válidas y bloquea cambios después del envío o la entrega."),
    ("Strategy", "ShippingStrategy y tres estrategias concretas", "Calcula el costo estándar, express o internacional sin cambiar la clase Order."),
    ("Observer", "OrderObserver y tres suscriptores", "Envía eventos al cliente, la bodega y la auditoría cuando cambia el estado."),
    ("Command (opcional)", "OrderCommand, CommandInvoker y comandos concretos", "Encapsula cambios de dirección y descuentos para poder deshacerlos antes del envío."),
]
table = doc.add_table(rows=1, cols=3)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.autofit = False
widths = [Inches(1.55), Inches(2.35), Inches(2.95)]
for i, text in enumerate(("Patrón", "Clases principales", "Responsabilidad en el sistema")):
    table.columns[i].width = widths[i]
    cell = table.rows[0].cells[i]
    cell.width = widths[i]
    set_cell_text(cell, text, bold=True)
    set_cell_shading(cell)
for row in pattern_rows:
    cells = table.add_row().cells
    for i, text in enumerate(row):
        cells[i].width = widths[i]
        set_cell_text(cells[i], text)
set_table_borders(table)

doc.add_page_break()
add_heading(doc, "Descripción de las clases")
add_body(doc, "Las clases se organizan por responsabilidad. Esta separación permite cambiar una regla o añadir una estrategia sin reescribir el flujo completo del pedido.")
class_rows = [
    ("Order", "Representa el pedido. Conserva productos, destino, estrategia de envío, estado y observadores; calcula subtotal, envío y total."),
    ("OrderItem", "Representa un producto del pedido con SKU, cantidad y precio unitario; calcula el subtotal del artículo."),
    ("OrderStatus", "Enumera los estados visibles: Pendiente, Pagado, En preparación, Enviado, Entregado y Cancelado."),
    ("OrderState / OrderStates", "OrderState define las operaciones de estado. OrderStates mantiene las implementaciones concretas y sus transiciones."),
    ("OrderEvent / OrderObserver", "OrderEvent registra pedido, estado anterior, estado nuevo y fecha. OrderObserver define las notificaciones."),
    ("ShippingStrategy", "Define el cálculo y el nombre de una modalidad de envío; permite intercambiar la estrategia antes del pago."),
    ("StandardShipping, ExpressShipping, InternationalShipping", "Implementan los cálculos Estándar, Express (factor 1,8) e Internacional (recargo aduanero)."),
    ("OrderValidator", "Clase abstracta que enlaza validadores y detiene la cadena cuando uno rechaza el pedido."),
    ("StockValidator, FraudValidator, CoverageValidator", "Comprueban disponibilidad, umbral sospechoso para clientes sin historial y ruta logística al destino."),
    ("ValidationResult / OrderService", "ValidationResult comunica aceptación o motivo de rechazo. OrderService ejecuta la cadena y paga si el pedido es aceptado."),
    ("CustomerNotifier", "Registra los mensajes de estado enviados al cliente."),
    ("WarehouseListener", "Registra los pedidos que pasan a Pagado para activar la preparación en bodega."),
    ("AuditLogger / AuditEntry", "AuditLogger guarda una entrada con la fecha y los estados anterior y nuevo de cada transición."),
    ("OrderCommand / CommandInvoker", "OrderCommand define ejecutar y deshacer. CommandInvoker conserva y revierte el último comando."),
    ("ChangeAddressCommand / ApplyDiscountCommand", "Cambian dirección y descuento, respectivamente, y restauran el valor anterior al deshacer."),
    ("OrderProcessingDemo", "Solicita datos por consola, configura validadores y observadores, procesa el pedido y muestra el resumen."),
    ("OrderProcessingTest", "Ejecuta 12 comprobaciones automatizadas con las herramientas estándar del JDK."),
]
table = doc.add_table(rows=1, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.autofit = False
widths = [Inches(2.45), Inches(4.4)]
for i, text in enumerate(("Clase o grupo", "Descripción")):
    table.columns[i].width = widths[i]
    table.rows[0].cells[i].width = widths[i]
    set_cell_text(table.rows[0].cells[i], text, bold=True)
    set_cell_shading(table.rows[0].cells[i])
for row in class_rows:
    cells = table.add_row().cells
    for i, text in enumerate(row):
        cells[i].width = widths[i]
        set_cell_text(cells[i], text, bold=(i == 0))
set_table_borders(table)

doc.add_page_break()
add_heading(doc, "Diagrama UML de clases")
add_body(doc, "El diagrama presenta las clases principales y las relaciones entre el pedido, la validación, el envío, las notificaciones y los comandos opcionales.")
add_figure(doc, IMG["classes"], 5.55, "Figura 1. Diagrama UML de clases del sistema UNIAJC Logistics.", "Diagrama de clases UML con paquetes de aplicación, pedido, validación, envío, notificaciones y comandos.")

doc.add_page_break()
add_heading(doc, "Diagrama UML de secuencia")
add_body(doc, "La secuencia resume la interacción desde el ingreso de datos por consola. Si una validación falla, el pedido se rechaza; si todas pasan, se paga, avanza de estado y se notifica a los observadores.")
add_figure(doc, IMG["sequence"], 6.75, "Figura 2. Secuencia de validación y procesamiento de un pedido.", "Diagrama de secuencia desde el ingreso de datos hasta el resumen o rechazo del pedido.")

doc.add_page_break()
add_heading(doc, "Pruebas unitarias")
add_body(doc, "La suite ejecuta 12 comprobaciones independientes con una clase de prueba propia y las aserciones disponibles en Java. No requiere Maven, JUnit ni descargas. La tarea de VS Code compila el código y muestra cada resultado en la terminal.")
test_rows = [
    ("1", "La cadena acepta un pedido válido."),
    ("2", "El inventario insuficiente rechaza el pedido."),
    ("3", "El fraude rechaza un monto sospechoso sin historial."),
    ("4", "La cobertura rechaza un destino no atendido."),
    ("5", "Se bloquean transiciones inválidas y cambios tras la entrega."),
    ("6", "No se puede cancelar un pedido enviado."),
    ("7", "La estrategia de envío se recalcula y no se cambia después del pago."),
    ("8", "Cliente, bodega y auditoría reciben los eventos correspondientes."),
    ("9", "Se pueden deshacer cambios de dirección y descuentos."),
    ("10", "Los comandos administrativos se bloquean después del envío."),
    ("11", "Se puede agregar una estrategia sin modificar Order (principio abierto/cerrado)."),
    ("12", "Se emite una notificación por cada transición exitosa."),
]
table = doc.add_table(rows=1, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.autofit = False
widths = [Inches(0.55), Inches(6.3)]
for i, text in enumerate(("N.º", "Comprobación")):
    table.columns[i].width = widths[i]
    table.rows[0].cells[i].width = widths[i]
    set_cell_text(table.rows[0].cells[i], text, bold=True)
    set_cell_shading(table.rows[0].cells[i])
for row in test_rows:
    cells = table.add_row().cells
    for i, text in enumerate(row):
        cells[i].width = widths[i]
        set_cell_text(cells[i], text)
set_table_borders(table)
p = doc.add_paragraph()
p.paragraph_format.space_before = Pt(5)
set_run(p.add_run("Resultado de la ejecución: 12 de 12 pruebas aprobadas."), bold=True)
add_figure(doc, IMG["tests"], 5.7, "Figura 3. Salida de la ejecución de las 12 pruebas en la terminal.", "Terminal de VS Code que muestra las doce comprobaciones aprobadas y el resultado 12 de 12.")

doc.add_page_break()
add_heading(doc, "Ejemplo de ejecución en la terminal")
add_body(doc, "La demo solicita identificador, cantidad de productos, SKU, cantidades, precios, existencias, peso, destino, historial del cliente y modalidad de envío. En el ejemplo se procesan dos productos con envío Express y destino Cali.")
example_rows = [
    ("Producto 1", "21 unidades × $150", "$3.150"),
    ("Producto 2", "16 unidades × $120", "$1.920"),
    ("Subtotal", "Suma de los productos", "$5.070"),
    ("Envío Express", "($10.000 + 13 kg × $2.000) × 1,8", "$64.800"),
    ("Total", "Subtotal + envío", "$69.870"),
]
table = doc.add_table(rows=1, cols=3)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.autofit = False
widths = [Inches(1.55), Inches(3.7), Inches(1.6)]
for i, text in enumerate(("Concepto", "Cálculo", "Valor")):
    table.columns[i].width = widths[i]
    table.rows[0].cells[i].width = widths[i]
    set_cell_text(table.rows[0].cells[i], text, bold=True)
    set_cell_shading(table.rows[0].cells[i])
for row in example_rows:
    cells = table.add_row().cells
    for i, text in enumerate(row):
        cells[i].width = widths[i]
        set_cell_text(cells[i], text, bold=(i == 0))
set_table_borders(table)
add_body(doc, "El pedido termina en estado Entregado. La salida también registra cuatro notificaciones al cliente, una activación de bodega al pasar a Pagado y cuatro eventos de auditoría.")
add_figure(doc, IMG["demo"], 5.9, "Figura 4. Ejemplo de ingreso de datos y resumen final en la consola.", "Captura de terminal con un pedido de dos productos, destino Cali, envío Express y estado final Entregado.")

doc.add_page_break()
add_heading(doc, "Conclusión")
add_body(doc, "El prototipo integra los patrones de comportamiento requeridos en un flujo de pedidos funcional. La cadena de validación separa las comprobaciones; State controla el ciclo de vida; Strategy permite variar el cálculo del envío; Observer distribuye los eventos; y Command ofrece reversión para operaciones administrativas. La ejecución de consola y las 12 pruebas aprobadas muestran el comportamiento esperado en escenarios válidos, rechazos, transiciones prohibidas y extensión de estrategias.")

add_heading(doc, "Ejecución de las pruebas")
add_body(doc, "En Visual Studio Code, abra la carpeta del proyecto y seleccione Terminal, Run Task, Ejecutar pruebas unitarias (sin Maven). La terminal compila las fuentes con Java 17 y finaliza con el conteo de pruebas aprobadas. Para capturar pedidos interactivos, use la configuración de depuración UNIAJC Logistics: ejecutar demo.")

doc.save(OUT)
print(OUT)
