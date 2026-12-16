Feature: Bookings API (mirror of the REST Assured scenarios, plus negative cases)

  Background:
    * url baseUrl
    * def randomBooking = read('classpath:karate/helpers/booking-data.js')
    * def auth = callonce read('classpath:karate/helpers/login.feature')
    * def token = auth.token
    * configure retry = { count: 10, interval: 1000 }

  Scenario: A booking created through the API receives an identifier
    * def booking = randomBooking()
    Given path 'api', 'booking'
    And request booking
    When method post
    Then status 201
    And match response contains
      """
      {
        bookingid: '#number',
        roomid: 1,
        firstname: 'Karate',
        lastname: '#(booking.lastname)',
        depositpaid: true
      }
      """
    And match response.bookingdates == { checkin: '#(booking.bookingdates.checkin)', checkout: '#(booking.bookingdates.checkout)' }
    And assert response.bookingid > 0

  Scenario: A created booking generates a "new booking" message in the admin inbox
    * def booking = randomBooking()
    * def guest = booking.firstname + ' ' + booking.lastname
    Given path 'api', 'booking'
    And request booking
    When method post
    Then status 201

    # another microservice generates the message, so poll until it shows up
    Given path 'api', 'message'
    And cookie token = token
    And retry until response.messages.filter(function(m){ return m.name == guest && m.subject == 'You have a new booking!' }).length > 0
    When method get
    Then status 200

  Scenario: Booking the same room for the same dates twice returns 409
    * def booking = randomBooking()
    Given path 'api', 'booking'
    And request booking
    When method post
    Then status 201

    Given path 'api', 'booking'
    And request booking
    When method post
    Then status 409
    And match response == { error: '#string' }

  Scenario: An invalid booking returns 400 with the validation errors
    * def booking = randomBooking()
    * set booking.firstname = 'Al'
    Given path 'api', 'booking'
    And request booking
    When method post
    Then status 400
    And match response == { errors: '#[_ > 0] #string' }
    And match response.errors contains 'size must be between 3 and 18'
