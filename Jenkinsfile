pipeline {
  agent {
    docker { image 'gradle:8.10.2-jdk21' }
  }

  options { timestamps() }

  stages {
    stage('Verify toolchain') {
      steps {
        sh 'java -version'
        sh 'gradle --version'
      }
    }

    stage('Build & Test') {
      steps {
        sh 'gradle clean test'
      }
      post {
        always {
          junit 'build/test-results/test/*.xml'
        }
      }
    }

    stage('Assemble') {
      steps {
        sh 'gradle assemble'
      }
      post {
        success {
          archiveArtifacts artifacts: 'build/libs/*.jar', fingerprint: true, onlyIfSuccessful: true
        }
      }
    }
  }
}

//might need updating once we have jacoco and some testcases
//pipeline to our repo has been created