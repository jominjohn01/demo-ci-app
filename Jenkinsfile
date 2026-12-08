pipeline {
  agent any
  options { timestamps(); disableConcurrentBuilds() }
  triggers { pollSCM('H/2 * * * *') }
  environment {
    IQ_URL = 'http://172.31.0.55:8070'
    IQ_APP = 'demo-app'
    CLI    = '/opt/iq/nexus-iq-cli.jar'
    DEPLOY = '/opt/demo-ci-app'
  }
  stages {
    stage('Build and unit test') {
      steps { sh 'mvn -B -q clean verify' }
      post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml' } }
    }
    stage('Collect runtime dependencies') {
      steps {
        sh 'mvn -B -q org.apache.maven.plugins:maven-dependency-plugin:3.6.1:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib'
        sh 'ls -1 target/lib'
      }
    }
    stage('Sonatype Lifecycle gate') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'iq-scanner',
                                          usernameVariable: 'IQ_USER',
                                          passwordVariable: 'IQ_PASS')]) {
          sh '''
            java -jar "$CLI" -a "$IQ_USER:$IQ_PASS" -i "$IQ_APP" -s "$IQ_URL" \
                 -t build -nc -r iq-result.json target/lib
          '''
        }
      }
    }
    stage('Package') {
      steps {
        sh '''
          rm -rf dist && mkdir -p dist
          cp target/demo-ci-app-1.0.0.jar dist/app.jar
          cp -r target/lib dist/lib
        '''
        archiveArtifacts artifacts: 'dist/**', fingerprint: true
      }
    }
    stage('Deploy to staging') {
      steps {
        sh '''
          rm -rf "$DEPLOY/lib"
          cp -r dist/lib "$DEPLOY/lib"
          cp dist/app.jar "$DEPLOY/app.jar"
          sudo /usr/bin/systemctl restart demo-ci-app
          sleep 4
          curl -sf http://localhost:8085/
        '''
      }
    }
  }
  post {
    always  { archiveArtifacts artifacts: 'iq-result.json', allowEmptyArchive: true }
    success { echo 'Pipeline passed: scanned, packaged and deployed.' }
    failure { echo 'Pipeline failed: check which stage turned red.' }
  }
}
