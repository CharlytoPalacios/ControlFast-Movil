ControlFast — App Móvil Garzón (Android / Kotlin)

Aplicación móvil diseñada para el equipo de salón (garzones/meseros) dentro del ecosistema ControlFast. Su objetivo principal es agilizar la toma de comandas, reducir la carga cognitiva durante horas punta y coordinar en tiempo real con Cocina y Administración operando de forma 100 % local (LAN), sin depender de internet ni de servidores en la nube.

🎯 Motivo y Enfoque del Proyecto

En la operación diaria de un restaurante, los cuellos de botella suelen ocurrir por falta de comunicación entre el salón y la cocina, errores de escritura en papel, desconocimiento del stock en tiempo real y saturación visual.

ControlFast Garzón nace para resolver esos problemas bajo cuatro pilares:

Autonomía Local (Zero Cloud Dependency): Funciona sobre la red Wi-Fi interna (LAN) del restaurante. Si se corta internet, el servicio no se detiene.

Bajo Consumo y Alto Rendimiento: Cronómetros pasivos basados en marcas de tiempo (0 % de consumo de CPU en segundo plano) y modelos de datos inmutables (data class) para evitar errores de concurrencia.

Alertas 100 % Visuales (Sin Sonido ni Vibración): En un entorno gastronómico ruidoso, los avisos de platos listos, mesas inactivas o instrucciones administrativas se comunican mediante indicadores visuales temporales y colores de urgencia.

Adaptabilidad Operativa: Interfaz intuitiva pensada tanto para personal nuevo como experimentado, con dos modos de trabajo intercambiables (Sistema Cuadrático y Vista Rápida).

⚙️ Usos Principales

Gestión de Mesas y Sectores: Visualización del estado de cada mesa en tiempo real (libre, ocupada, esperando pedido) organizada por sectores deslizables.

Toma de Comandas y Modificadores Rápidos: Registro ágil de platos, bebidas y especificaciones del cliente ("sin cebolla", "término 3/4") con soporte para agregar nuevas rondas de pedidos dentro de una mesa ya abierta.

Control de Stock en Vivo: Visualización separada entre productos disponibles y agotados, bloqueando el envío de platos sin stock antes de que lleguen a cocina.

Trabajo Colaborativo en Mesas: Permite que dos o más garzones ayuden en una misma mesa agregando ítems de forma independiente y trazable sin sobrescribir la orden del compañero.

Perfil, Presencia y Turnos:

Acceso seguro por sesión con 3 estados operativos: ACTIVO (en servicio), DESCANSO (en pausa/colación, midiendo el tiempo de pausa y silenciando alertas nuevas) y DESCONECTADO.

Acceso a su calendario personal de turnos (solo lectura individual, sin bloquear turnos extras de último minuto).

Checklist de Tareas con Auditoría: Dos listas separadas (Activas vs Completadas) con cronómetro integrado. Si al cerrar sesión quedan tareas sin completar, el sistema las marca automáticamente como INCUMPLIDA y genera un registro de falta para Administración.

Resumen de Jornada: Al cerrar turno, consolida automáticamente mesas atendidas, pedidos realizados, propinas acumuladas y tiempo total trabajado.

🔄 Funcionamiento Técnico y Arquitectura (domain/)

La lógica de negocio de la app móvil está desacoplada de la interfaz gráfica (Jetpack Compose) y organizada en módulos independientes:

com.example.garzoncontrolfast/
└── domain/
    ├── temporizador/     # CronometroTurno (cálculo pasivo por timestamp, 0% CPU)
    ├── perfil_garzon/    # PerfilGarzon, EstadoGarzon (ACTIVO/DESCANSO/DESCONECTADO), login seguro
    ├── resumen_garzon/   # ResumenJornadaGarzon y GestorResumenJornada (cierre de turno)
    ├── menu_modelo/      # Catálogo, categorías y bloqueo de productos agotados
    ├── comanda_modelo/   # Comanda, líneas con trazabilidad por garzón y validaciones
    ├── mesa_modelo/      # Estado de mesas, sectores y trabajo multi-garzón
    ├── tarea_modelo/     # Tarea, dual checklist y RegistroFaltaTarea al cierre
    ├── alerta_modelo/    # AlertaBase (sealed class), AlertaMesaInactiva y AlertaPersonalizada
    └── horario_garzon/   # TurnoGarzon (consulta estrictamente personal)


Ciclo de Vida de una Sesión

Login: El garzón ingresa sus credenciales y su nombre visible (validado: sin números y menor a 20 caracteres). El estado inicia en ACTIVO y arranca su CronometroTurno.

Operación en Salón: Toca mesas, envía pedidos a cocina, consulta stock, marca tareas y recibe alertas visuales (banners temporales de 20 segundos + bandeja de historial para severidades MEDIA, ALTA y CRITICA).

Descanso / Pausa: Si cambia a DESCANSO, se inicia un cronómetro de pausa y se avisa al equipo por red LAN.

Cierre de Turno: Se detienen los cronómetros, se auditan las tareas pendientes (generando RegistroFaltaTarea si corresponde), se emite el ResumenJornadaGarzon y se limpia la memoria local.

🌐 Conectividad: ¿A qué se conecta?

La app móvil no se conecta directamente a otros celulares ni directamente al monitor de cocina. Toda la comunicación pasa por el Núcleo Central ControlFast (Servidor LAN en Java, puerto 8080), que corre en segundo plano en el computador principal del local.

+-----------------------------------+
|  APP GARZÓN (Móvil / Kotlin)      |
|  - Toma comandas y gestiona mesas |
|  - Recibe alertas de plato listo  |
+-----------------------------------+
                 ^
                 |  Red Wi-Fi Local (LAN) — Puerto 8080
                 |  JSON vía HTTP REST / WebSockets
                 v
+-------------------------------------------------------------+
|  NÚCLEO CENTRAL CONTROLFAST (Servidor Java en segundo plano)|
|  - Fuente Única de Verdad (estado en RAM ultra rápido)      |
|  - Persistencia silenciosa en Base de Datos                 |
|  - Difusión (Broadcast) en tiempo real a todos los equipos  |
+-------------------------------------------------------------+
                 ^                             ^
                 |                             |
+---------------------------------+  +------------------------+
|  MONITOR COCINA (JavaFX)        |  |  PANEL ADMINISTRADOR   |
|  - Ve comandas con cronómetro   |  |  - Métricas y cierres  |
|  - Despacha con teclado numérico|  |  - Horarios y tareas   |
+---------------------------------+  +------------------------+


Contratos de Comunicación Principales

Hacia el servidor (CREAR_PEDIDO): Envía el JSON con el ID de mesa, ID de garzón, lista de productos y especificaciones.

Desde el servidor (PEDIDO_LISTO): Cuando cocina digita el número del pedido en su teclado numérico físico y presiona Enter, el núcleo notifica a la app del garzón que el plato está listo para retirar.

Sincronización en Equipo: El núcleo mantiene en memoria RAM la presencia de garzones en turno y fusiona los pedidos incrementales cuando dos compañeros atienden la misma mesa.

🛠️ Stack Tecnológico

Lenguaje: Kotlin

Interfaz de Usuario: Jetpack Compose + Material 3 (Temas seleccionables: Morado, Cielo, Azul)

Arquitectura: Separación por capas (domain/, data/, ui/) con inmutabilidad (data class) y StateFlow

Red Local (próxima fase data/network/): Cliente HTTP / WebSockets apuntando a la IP local del servidor Java en el puerto 8080
