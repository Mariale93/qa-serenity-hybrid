// Jenkins equivalent of the GitHub Actions workflow (same pipeline, different orchestrator).
// Requires an agent with Docker and JDK 17; it uses the Gradle wrapper (./gradlew).
pipeline {
    agent any
    options { timeout(time: 45, unit: 'MINUTES'); timestamps() }
    environment { BASE_URL = 'http://localhost:3003' }

    stages {
        stage('Unit tests + ArchUnit') {
            steps { sh './gradlew --console=plain test' }
        }
        stage('Start SUT') {
            steps {
                dir('sut') {
                    sh './scripts/setup.sh'
                    sh 'docker compose up -d --build --wait --wait-timeout 600'
                }
            }
        }
        stage('Serenity scenarios') {
            steps { sh './gradlew --console=plain cucumber -DbaseUrl=$BASE_URL -Dheadless.mode=true' }
        }
        stage('API contract tests') {
            steps { sh './gradlew --console=plain contract -DbaseUrl=$BASE_URL' }
        }
        stage('Performance smoke') {
            steps { sh './gradlew -p performance --console=plain gatlingRun --simulation com.maria.qaperf.SmokeSimulation --non-interactive -DbaseUrl=$BASE_URL -Dslo.p95.ms=300 -Dslo.p99.ms=600' }
        }
    }
    post {
        always {
            archiveArtifacts artifacts: 'build/serenity/**, build/allure-results/**, allure-results/**, build/reports/tests/**, performance/build/reports/gatling/**', allowEmptyArchive: true
            junit allowEmptyResults: true, testResults: 'build/test-results/**/*.xml'
            dir('sut') { sh 'docker compose down -v || true' }
        }
    }
}
