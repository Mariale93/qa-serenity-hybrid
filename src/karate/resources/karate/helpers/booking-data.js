// Builds a VALID booking according to the platform's real rules
// (firstname 3-18, lastname 3-30, phone 11-21, valid email, checkout after checkin).
// Dates fall far in the future and are random, so repeated runs do not collide (409).
// Usage in a feature:  * def randomBooking = read('classpath:karate/helpers/booking-data.js')
//                      * def booking = randomBooking()
function() {
  var LocalDate = Java.type('java.time.LocalDate');
  var days = Math.floor(Math.random() * 18000) + 30;
  var suffix = Math.floor(Math.random() * 900000) + 100000;
  var checkin = LocalDate.now().plusDays(days);
  var checkout = checkin.plusDays(Math.floor(Math.random() * 6) + 1);
  return {
    roomid: 1,
    firstname: 'Karate',
    lastname: 'User' + suffix,
    email: 'karate.' + suffix + '@example.com',
    phone: '3001234' + suffix,
    depositpaid: true,
    bookingdates: { checkin: checkin.toString(), checkout: checkout.toString() }
  };
}
