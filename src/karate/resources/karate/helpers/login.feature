@ignore
Feature: Helper - admin login (called by other features, not run on its own)

  Scenario: Obtain an admin token
    Given url baseUrl
    And path 'api', 'auth', 'login'
    And request { username: '#(adminUsername)', password: '#(adminPassword)' }
    When method post
    Then status 200
    * def token = response.token
