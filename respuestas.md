# Refactorizacion con patrones de comportamiento

## Problemas del codigo original

El sistema tenia varios problemas de acoplamiento.

1. El calculo del SLA dependia de varios if/else dentro de la clase principal. Si se agregaba un nuevo tipo de cliente habia que modificar el metodo principal.

2. La asignacion del ticket estaba hardcodeada con if/else segun la severidad.

3. Las notificaciones estaban directamente conectadas con Email, Slack y Billing. Si se queria agregar otro sistema habia que modificar la clase HelpDesk.

Esto viola el principio Open/Closed porque el codigo no esta abierto a extension sin modificarlo.

## Strategy

Se creo la interfaz ISlaStrategy.

Cada tipo de cliente tiene su propia estrategia:

- PremiumSlaStrategy
- EnterpriseSlaStrategy
- StandardSlaStrategy

De esta forma el calculo del tiempo se separa de la clase principal.

## Chain of Responsibility

Se creo una cadena de soporte:

LevelOneSupport  
LevelTwoSupport  
ManagerSupport

Cada handler intenta resolver el ticket segun su nivel.  
Si no puede resolverlo lo pasa al siguiente.

Esto permite agregar nuevos niveles sin modificar los existentes.


## Observer

Se creo la interfaz ISupportObserver.

Los servicios que reciben notificaciones son:

EmailService  
SlackService  
BillingService

La clase HelpDesk solo notifica a los observadores registrados.

De esta forma se pueden agregar nuevas notificaciones sin modificar el sistema principal.