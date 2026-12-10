@api
Feature: API de reservas (capa de datos)
  Como QA quiero validar el backend sin abrir un navegador
  Para detectar fallos de integración entre microservicios lo antes posible (shift-left)

  Scenario: Una reserva creada por API recibe un identificador
    Given María crea una reserva para la habitación 1 mediante la API
    Then la plataforma debería haberle asignado un identificador de reserva

  Scenario: Una reserva creada por API genera el mensaje de nueva reserva en la bandeja del admin
    Given María crea una reserva para la habitación 1 mediante la API
    And María obtiene un token de administradora válido
    Then la API de mensajes debería listar "You have a new booking!" para esa reserva
