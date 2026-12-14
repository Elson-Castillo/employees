pipeline {
    agent any

    tools {
        jdk 'JDK 21'
    }

    options {
        timestamps()
    }

    triggers {
        pollSCM('* * * * *')
    }

    stages {
        stage('Build and test') {
            steps {
                script {
                    if (isUnix()) {
                        sh './mvnw clean verify'
                    } else {
                        bat 'mvnw.cmd clean verify'
                    }
                }
            }
        }

        stage('Archive executable JAR') {
            steps {
                archiveArtifacts(
                        artifacts: 'target/empleados-*.jar',
                        fingerprint: true)
            }
        }
    }

    post {
        always {
            junit(
                    testResults: 'target/surefire-reports/TEST-*.xml',
                    allowEmptyResults: true)
        }
    }
}
