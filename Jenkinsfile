pipeline {
    agent any
    tools { maven 'maven' }
    options { timestamps(); disableConcurrentBuilds() }
    environment {
        APP_IMAGE = 'lab30-springboot'
        CONTAINER_NAME = 'lab30-app'
    }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build and test') {
            steps { bat 'mvn -B clean verify' }
        }
        stage('Build Docker image') {
            steps { bat 'docker build -t %APP_IMAGE%:%BUILD_NUMBER% -t %APP_IMAGE%:latest .' }
        }
        stage('Deploy locally') {
            steps {
                bat 'docker rm -f %CONTAINER_NAME% 2>NUL || exit /B 0'
                bat 'docker run -d --name %CONTAINER_NAME% -p 8585:8282 %APP_IMAGE%:%BUILD_NUMBER%'
            }
        }
    }
    post {
        success { echo 'Application available at http://localhost:8585' }
        failure { echo 'Pipeline failed. Review the stage logs above.' }
    }
}
