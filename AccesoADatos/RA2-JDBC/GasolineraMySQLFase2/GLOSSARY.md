# Glosario del dominio — Gasolinera

Este glosario fija el vocabulario común de la aplicación de gasolinera y su ampliación de tienda. Define conceptos del negocio, no clases ni tablas.

## Red de estaciones y surtidores

**Estación**:
Gasolinera gestionada por la empresa, identificada por un código interno único, con nombre comercial, dirección, teléfono y fecha de apertura.
_Evitar_: Gasolinera, tienda, punto de venta cuando se hable de la estación completa.

**Configuración de facturación**:
Ficha única de una **estación** que contiene su serie de tickets, el siguiente número a utilizar y el texto al pie de los justificantes. No es la información fiscal de la empresa.
_Evitar_: Datos fiscales, serie fiscal.

**Surtidor**:
Equipo de una **estación** que dispensa un combustible, con código de equipo único en la empresa, número visible dentro de la estación y estado de servicio.
_Evitar_: Bomba, expendedor (reservado para la función del empleado).

**Estado de surtidor**:
Situación de servicio de un **surtidor**: operativo, averiado o fuera de servicio. Un surtidor averiado o fuera de servicio sigue perteneciendo a su **estación**.

## Personal, funciones y supervisión

**Empleado**:
Persona que trabaja para la empresa, con número interno único, documento de identidad, nombre, al menos un medio de contacto y fecha de incorporación. Está adscrita a una única **estación** en cada momento, aunque sus ventas anteriores conservan la estación donde se hicieron.

**Estación de adscripción**:
**Estación** a la que pertenece un **empleado** en la actualidad. Puede cambiar sin alterar la autoría ni la estación de sus operaciones pasadas.

**Supervisor**:
**Empleado** que supervisa a otro empleado. Un empleado puede no tener supervisor o tener uno solo; un supervisor puede supervisar a varios. La supervisión no es una **función** laboral.

**Ciclo de supervisión**:
Relación en la que un **empleado** acaba siendo, directa o indirectamente, su propio supervisor. No está permitida.

**Función**:
Tipo de responsabilidad laboral que un **empleado** puede desempeñar: cajero, expendedor, responsable de tienda o jefe de estación. Se identifica por un código y un nombre.

**Asignación de función**:
Periodo durante el cual un **empleado** desempeña una **función** concreta, con fecha de inicio, fecha de fin cuando termina y condiciones específicas. Un empleado puede tener varias asignaciones vigentes de funciones distintas, pero no periodos solapados de la misma función.

**Detalle de función**:
Condición específica asociada a una **asignación de función**: límite de devolución para el cajero, acreditación y caducidad para el expendedor, presupuesto de compras para el responsable de tienda o nivel de autorización para el jefe de estación. En el alcance actual es un dato descriptivo validado y visible; el enunciado no define operaciones de rechazo basadas en él.

**Recuperar una función**:
Volver a desempeñar una **función** después de un periodo anterior finalizado, mediante una nueva **asignación de función** con sus propias condiciones. La asignación anterior se conserva intacta.

## Clientes y fidelización

**Cliente registrado**:
Persona identificada en la tienda con un código de cliente único, nombre y al menos un medio de contacto (teléfono o correo electrónico); la matrícula es opcional. Puede no tener tarjeta de fidelización.

**Cliente anónimo**:
Compra de tienda no asociada a ningún **cliente registrado**; la venta se conserva con cliente ausente.

**Matrícula**:
Identificación opcional de un vehículo asociada a un **cliente registrado**; si se informa, no puede repetirse.

**Tarjeta de fidelización**:
Tarjeta identificada por un número único, con fecha de emisión, que puede estar sin titular o asignada a un **cliente registrado**. Un cliente puede tener como máximo una tarjeta y una tarjeta pertenece como máximo a un cliente.

**Tarjeta sin asignar**:
**Tarjeta de fidelización** emitida en un lote que todavía no tiene cliente ni fecha de asignación.

**Lote de tarjetas**:
Conjunto de **tarjetas de fidelización** que se registran antes de entregarlas a clientes.

## Catálogo, proveedores y precios

**Producto**:
Artículo del catálogo identificado por una referencia comercial única, con descripción, precio de venta vigente y estado de comercialización. Conserva su identidad aunque esté retirado.

**Modalidad de producto**:
Forma estable de venta de un **producto**: envasado (unidades completas) o granel (kilogramos con precisión de pesada). Un producto pertenece a una sola modalidad durante toda su comercialización y no puede cambiarla.

**Producto envasado**:
**Producto** que se vende por unidades enteras positivas e indica el formato del envase.

**Producto a granel**:
**Producto** que se vende por kilogramos, admite cantidad decimal y conserva la precisión de pesada admitida.

**Producto activo** / **producto retirado**:
Estado de comercialización de un **producto**. Un producto retirado no puede añadirse a líneas nuevas de venta, pero sigue siendo identificable en operaciones antiguas y conserva al menos su último acuerdo de suministro.

**Precio de venta**:
Importe monetario vigente asignado a un **producto** en el catálogo; debe ser positivo y tener como máximo dos decimales.

**Precio unitario aplicado**:
Precio de venta que se cobró realmente en una **línea de venta**. Se conserva en la línea y no cambia aunque el precio del catálogo cambie después.

**Importe de línea**:
Resultado de multiplicar la cantidad vendida por el **precio unitario aplicado**, redondeado a dos decimales con criterio común `HALF_UP`.

**Redondeo monetario**:
Criterio de redondeo a dos decimales con `HALF_UP` aplicado a importes y reintegros, con tope al importe disponible en la línea cuando se trata de devoluciones parciales.

**Proveedor**:
Empresa con la que existe al menos un **acuerdo de suministro**, identificada por un código interno único, identificación fiscal, razón social y datos de contacto.

**Acuerdo de suministro**:
Relación entre un **proveedor** y un **producto** con la referencia que usa el proveedor, el precio de compra acordado y el plazo habitual de entrega. No puede haber más de un acuerdo para el mismo proveedor y producto, y todo proveedor y todo producto deben conservar al menos uno.

**Historial de precios**:
Registro automático de cada cambio real del **precio de venta** de un producto: producto afectado, precio anterior, precio nuevo y fecha y hora. No se genera al crear el producto, al guardar el mismo precio, al cambiar solo la descripción ni al deshacer la transacción que contenía el cambio.

## Campañas

**Campaña**:
Acción promocional con código único, nombre, descripción opcional, fecha de inicio y fecha de fin no anterior a la de inicio. Puede existir antes de tener inscritos y un cliente puede no participar en ninguna.

**Inscripción en campaña**:
Relación entre un **cliente registrado** y una **campaña** que conserva la fecha de inscripción. No se repite la misma pareja cliente-campaña; la fecha de inscripción no está restringida al periodo de la campaña.

## Ventas, cobros y devoluciones

**Venta**:
Operación de tienda realizada en una **estación** por un **empleado**, con referencia de ticket única, fecha y hora y, opcionalmente, un **cliente registrado**. Contiene al menos una **línea de venta** para considerarse registrada.

**Venta abierta**:
**Venta** en estado `ABIERTA`, que puede recibir líneas y pagos parciales mientras se completa el cobro.

**Venta pagada**:
**Venta** en estado `PAGADA`, con al menos una línea y una suma de pagos exactamente igual a su importe total. No se puede modificar ni añadir líneas ni pagos.

**Referencia de ticket**:
Identificador único de una **venta** en toda la empresa, formado automáticamente por la serie de tickets de la estación y su siguiente número (`serie-número`, por ejemplo `A-1001`).

**Línea de venta**:
Elemento de una **venta** con un número de orden único dentro del ticket, un **producto**, la cantidad vendida, el **precio unitario aplicado** y el **importe de línea**. Conserva sus valores históricos aunque cambie el catálogo.

**Pago de tienda**:
Cobro asociado a una **venta** con importe, fecha y hora y medio de pago (efectivo, tarjeta, transferencia u otro). Una venta puede tener varios pagos parciales cuyo total no puede superar el importe de la venta.

**Pago de repostaje**:
Registro histórico de la aplicación anterior que conserva cliente, fecha, importe, litros y combustible. Convive con los pagos de tienda en la persistencia sin reinterpretarse.

**Devolución**:
Registro de la devolución de una cantidad de una **línea de venta** de una **venta pagada**, con motivo, fecha y hora, empleado que la acepta, importe reintegrado e indicación de si es apta para reventa. No borra ni modifica la línea original.

**Devolución parcial**:
**Devolución** de una cantidad menor que la vendida en la línea original. Varias devoluciones parciales sucesivas no pueden superar la cantidad vendida ni el importe original de la línea.

**Importe reintegrado**:
Importe que se devuelve al cliente en una **devolución**, calculado con el **precio unitario aplicado** en la **línea de venta** original, redondeado a dos decimales `HALF_UP` y limitado a lo que queda pendiente de reintegrar en la línea.

**Apta para reventa**:
Indicación de que la mercancía devuelta podría volver a venderse. No implica que un producto a granel vuelva al dispensador ni genera gestión de existencias en esta fase.

## Incidencias

**Incidencia**:
Avería o situación de trabajo registrada en una **estación**, con referencia única, descripción, fecha y hora de apertura, estado y responsable opcional.

**Estado de incidencia**:
Situación de una **incidencia**: abierta, en curso, resuelta o cerrada.

**Responsable de incidencia**:
**Empleado** que atiende actualmente una **incidencia**. Puede no haber responsable y el responsable puede cambiar; no debe confundirse con el **supervisor** ni con las **funciones** del empleado.

## Proyecto y proceso

**Modo legado**:
Submenú que conserva las operaciones de clientes y pagos de repostaje sobre CSV/JSON de Fase 1 sin cambios funcionales y sin migración automática a MySQL.

**Historia de usuario (HU)**:
Ficha breve de una operación observable del menú, con su objetivo, criterios de aceptación, rechazos y trazabilidad. Se registra antes de implementarla.

**ADR (Architecture Decision Record)**:
Registro breve de una decisión de arquitectura y de sus alternativas y consecuencias.
