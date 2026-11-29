pipeline {
    agent any

    tools {
        // Numele trebuie sa coincida cu cel din Manage Jenkins -> Tools
        maven 'Maven 3.8.x'
        // JDK 21 vine deja din imaginea jenkins/jenkins:lts-jdk21
    }

    stages {
        stage('Checkout') {
            steps {
                // Pasul de clonare a codului
                // (cu "Pipeline script from SCM" poti folosi si: checkout scm)
                git branch: 'main', url: 'https://github.com/gdatcu/sl3-s22-practice.git'
            }
        }

        stage('Build & Test') {
            steps {
                echo 'Incepem rularea testelor pentru HapifyMe...'
                // Credentialele din Jenkins (ID: hapify-creds) devin variabile de mediu
                withCredentials([usernamePassword(
                        credentialsId: 'hapify-creds',
                        usernameVariable: 'HAPIFY_USER',
                        passwordVariable: 'HAPIFY_PASS')]) {
                    // '-Dtest=LoginTest' este optional, ruleaza doar un test specific
                    sh 'mvn clean test'
                }
            }
        }
    }

    post {
        always {
            // Rapoartele JUnit/TestNG -> graficul "Test Result Trend"
            // Daca pica teste, build-ul devine GALBEN (UNSTABLE)
            junit testResults: 'target/surefire-reports/TEST-*.xml',
                  allowEmptyResults: true

            // Arhivam rapoartele si log-urile pentru descarcare manuala
            archiveArtifacts artifacts: 'target/surefire-reports/**, logs/**/*.log',
                             allowEmptyArchive: true

            echo 'Pipeline-ul a terminat executia.'
        }
        success {
            echo 'Yey! Testele HapifyMe au trecut cu succes!'
        }
        failure {
            echo 'Alerta: Ceva nu a functionat la endpoint-ul /auth/login'
        }
    }
}
