@critical @hybrid
Feature: Reserva híbrida en Restful-Booker-Platform
  Como administradora de la plataforma
  Quiero que una reserva creada por API se refleje en el panel admin
  Para confirmar que la capa de API y la capa de UI están sincronizadas

  Scenario: Una reserva creada por API es visible en el panel admin tras evadir el login
    Given María crea una reserva para la habitación 1 mediante la API
    And María obtiene un token de administradora válido
    When María abre el panel admin inyectando su token de sesión
    And María navega a la sección de reservas
    Then la reserva creada debería verse en el panel admin
