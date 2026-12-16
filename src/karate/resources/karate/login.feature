Feature: Admin login (POST /api/auth/login)

  Background:
    * url baseUrl

  Scenario: Valid credentials return a session token in the body
    Given path 'api', 'auth', 'login'
    And request { username: '#(adminUsername)', password: '#(adminPassword)' }
    When method post
    Then status 200
    And match response == { token: '#string' }
    And assert response.token.length >= 8
