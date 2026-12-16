Feature: Rooms API (GET /api/room)

  Background:
    * url baseUrl

  Scenario: The room list matches the contract
    Given path 'api', 'room'
    When method get
    Then status 200
    And match header Content-Type contains 'application/json'
    And match response.rooms == '#[_ > 0]'
    And match each response.rooms contains
      """
      {
        accessible: '#boolean',
        description: '#string',
        features: '#[] #string',
        image: '#string',
        roomName: '#string',
        roomPrice: '#number',
        roomid: '#number',
        type: '#string'
      }
      """
