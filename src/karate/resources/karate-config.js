// Global Karate configuration. Override from the command line: ./gradlew karate -DbaseUrl=http://localhost:3003
function fn() {
  var baseUrl = karate.properties['baseUrl'] || java.lang.System.getenv('BASE_URL') || 'http://localhost:3003';
  karate.configure('connectTimeout', 10000);
  karate.configure('readTimeout', 30000);
  return {
    baseUrl: baseUrl.replace(/\/$/, ''),
    adminUsername: karate.properties['adminUsername'] || 'admin',
    adminPassword: karate.properties['adminPassword'] || 'password'
  };
}
