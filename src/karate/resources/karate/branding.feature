Feature: Branding API (GET /api/branding)

  Background:
    * url baseUrl

  Scenario: The branding matches the contract
    Given path 'api', 'branding'
    When method get
    Then status 200
    And match header Content-Type contains 'application/json'
    And match response contains { name: '#string', description: '#string', directions: '#string', logoUrl: '#string' }
    And match response.address contains { line1: '#string', line2: '#string', postTown: '#string', county: '#string', postCode: '#string' }
    And match response.contact contains { name: '#string', email: '#string', phone: '#string' }
    And match response.map contains { latitude: '#number', longitude: '#number' }
