
# Order Management System – Aplicación de SOLID

## 1. Información del equipo

- Grupo: 07
- Integrantes:
  - Juan Carlos Antamba
  - Rodrigo Andrade
  - Kevin Maquis

## 2. Objetivo

Mejorar el diseño del proyecto Order Management System mediante
la aplicación de los cinco principios SOLID, conservando su
comportamiento funcional.

## 3. Aplicación de los principios SOLID

| Principio | Violación identificada | Solución implementada | Beneficio obtenido |
|-----------|------------------------|-----------------------|--------------------|
| SRP       | `OrderService` tenía más de una razón para cambiar: además de coordinar el procesamiento (`processOrder`, `findOrder`), contenía la generación de facturas (`generateInvoice`) y la gestión de la confirmación (`sendNotification`, que además dependía de `NotificationService`). Cambiar el formato de la factura o el mensaje de confirmación obligaba a modificar la clase que procesa los pedidos, aunque el programa funcionara. | Se trasladó la generación de facturas a `InvoiceGenerator` y la confirmación del pedido a `OrderNotifier`. `OrderService` conserva la coordinación del procesamiento y delega en ambos componentes. | El formato de las facturas y el mensaje de confirmación pueden cambiar sin modificar `OrderService`. Clases más cohesivas, mayor mantenibilidad, menor riesgo de regresiones y componentes que se prueban por separado (`SolidScenariosTest`). |
| OCP       | `DiscountCalculator.finalAmount` decidía el porcentaje con una cadena `if / else if` sobre `customerType`. Cada tipo de cliente nuevo obligaba a modificar y volver a probar la misma lógica de cálculo, con riesgo de afectar los descuentos existentes. | Se creó el contrato `DiscountPolicy` (`appliesTo`, `percentage`) con una implementación por tipo de cliente (`RegularDiscountPolicy`, `PremiumDiscountPolicy`). `DiscountCalculator` recorre las políticas registradas en `DiscountPolicies` y aplica la que corresponda; si ninguna corresponde (OTHER) no hay descuento. No se trasladaron los condicionales a otra clase: cada regla vive en su propia política. | Los descuentos nuevos se agregan creando y registrando una política, sin modificar la lógica estable de `DiscountCalculator`. Se conservan REGULAR 5 %, PREMIUM 10 % y OTHER 0 %, y se reduce el riesgo de regresiones. El descuento VIP del 20 % se incorporó creando `VipDiscountPolicy` y registrándola, sin volver a modificar `DiscountCalculator` (10000 → 8000 centavos). |
| LSP       | El contrato de `Payment.pay()` prometía cobrar ahora el importe completo, pero `DeferredPayment` devuelve 0: el subtipo ofrecía una postcondición más débil que su tipo base. Para ocultar la incoherencia, `OrderService` preguntaba `payment instanceof DeferredPayment` y daba un tratamiento especial al tipo concreto, así que las modalidades no eran sustituibles. | Se redefinió el contrato de `Payment` de forma explícita y coherente con el negocio: `pay` devuelve lo cobrado en este momento, entre 0 y el importe (precondición: importe positivo). `CreditCardPayment` cobra el total y `DeferredPayment` cobra 0, ambos dentro del contrato. Se eliminó el `instanceof`: `OrderService` siempre invoca `payment.pay(amount)`. | Cualquier modalidad se usa a través del mismo contrato sin condicionales por tipo. Se conservan las reglas de negocio (inmediato 10000 → 10000, diferido 10000 → 0) y una modalidad nueva que respete el contrato funciona sin modificar `OrderService`. |
| ISP       | `NotificationService` agrupaba tres canales independientes (`sendEmail`, `sendSMS`, `sendPush`). `EmailNotification` solo envía correos, pero estaba obligada a implementar SMS y push lanzando `UnsupportedOperationException`, y `OrderNotifier` dependía de operaciones que nunca usa: un cambio en SMS o push afectaba a componentes que solo necesitan correo. | Se reemplazó la interfaz amplia por el contrato específico `EmailSender` (`sendEmail`). `EmailNotification` implementa solo `EmailSender` y `OrderNotifier` depende únicamente de él. Se eliminó `NotificationService`. No se crearon interfaces de SMS o push porque ningún canal las soporta todavía: se agregarán con su propio contrato cuando exista una implementación real. | El consumidor de confirmaciones depende solo de lo que utiliza y la implementación solo ofrece lo que soporta: desaparecen los métodos que fallaban en tiempo de ejecución. Los canales pueden evolucionar por separado y se conservan las confirmaciones por correo (A01, A02 y A03). |
| DIP       | `OrderService`, módulo de alto nivel que coordina el negocio, creaba y dependía directamente de `MemoryOrderRepository`, un detalle técnico de almacenamiento (y `OrderNotifier` creaba internamente `EmailNotification`). Cambiar el mecanismo de almacenamiento obligaba a modificar la lógica de procesamiento y no se podía probar con otra implementación. | Se creó el contrato `OrderRepository` (`save` guarda o reemplaza por id; `find` devuelve el pedido o `null`). `MemoryOrderRepository` lo implementa y se agregó `ListOrderRepository` como alternativa compatible. `OrderService` depende de `OrderRepository` y recibe por constructor el repositorio y el `OrderNotifier`; `OrderNotifier` recibe su `EmailSender`. `Main` es el punto de composición que selecciona las implementaciones. `DiscountCalculator` e `InvoiceGenerator` se siguen creando internamente porque son lógica propia, no detalles técnicos sustituibles. | El almacenamiento se sustituye sin modificar `OrderService`: los mismos escenarios (procesar, almacenar, consultar, pedido inexistente = `null`, facturas y confirmaciones) pasan con ambos repositorios. Además, la confirmación se prueba con un doble de prueba sin un canal real, y se reduce el acoplamiento con los detalles técnicos. |

## 4. Verificación funcional

| Comprobación | Resultado (PASS / FAIL) |
|--------------|-------------------------|
| Compilación y ejecución | |
| Ocho pruebas de regresión originales | |
| Descuento VIP del 20 % | |
| Pago inmediato y diferido | |
| Generación de facturas y notificaciones | |
| Funcionamiento con un repositorio alternativo | |

## 5. Conclusión grupal

Explica brevemente cuál fue la mejora de diseño más significativa
del proyecto y por qué.

Máximo 100 palabras.

## 6. Instrucciones de ejecución

Consultar el archivo GUIA_EJECUCION.md.

Si la refactorización requiere cambios en los comandos de
compilación o ejecución, actualizar dicho archivo.
