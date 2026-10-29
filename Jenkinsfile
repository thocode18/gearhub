pipeline {
  agent { label 'gearhub-linux' }
  options { timestamps(); skipDefaultCheckout(); disableConcurrentBuilds(); timeout(time: 40, unit: 'MINUTES'); buildDiscarder(logRotator(numToKeepStr: '20')) }
  triggers { pollSCM('H/5 * * * *') }
  parameters {
    booleanParam(name: 'PUBLISH', defaultValue: false, description: 'Enable registry push and deployment after credentials and VPS are configured')
    string(name: 'REGISTRY_NAMESPACE', defaultValue: '', description: 'Lowercase GHCR owner/repository prefix')
  }
  stages {
    stage('Checkout') { steps { deleteDir(); checkout scm; sh 'git rev-parse HEAD > commit-sha.txt' } }
    stage('Backend verification') { steps { dir('backend') { sh 'sh mvnw -B -ntp verify' } } }
    stage('Frontend verification') { steps { dir('frontend') { sh 'npm ci && npm run format:check && npm run build && npm test' } } }
    stage('Browser journeys') { steps { sh 'bash scripts/ci-e2e.sh' } }
    stage('Publish immutable images') {
      when { allOf { expression { params.PUBLISH }; not { changeRequest() }; anyOf { branch 'main'; buildingTag() } } }
      steps {
        script { if (!(params.REGISTRY_NAMESPACE ==~ /[a-z0-9][a-z0-9._\/-]+/)) { error('Set a valid GHCR namespace') } }
        withCredentials([usernamePassword(credentialsId: 'gearhub-ghcr', usernameVariable: 'GHCR_USER', passwordVariable: 'GHCR_TOKEN')]) {
          sh '''set +x
            printf '%s' "$GHCR_TOKEN" | docker login ghcr.io -u "$GHCR_USER" --password-stdin
            sha=$(cat commit-sha.txt)
            docker tag gearhub-api:local "ghcr.io/$REGISTRY_NAMESPACE-api:$sha"
            docker tag gearhub-web:local "ghcr.io/$REGISTRY_NAMESPACE-web:$sha"
            docker push "ghcr.io/$REGISTRY_NAMESPACE-api:$sha"
            docker push "ghcr.io/$REGISTRY_NAMESPACE-web:$sha"
            docker logout ghcr.io
          '''
        }
      }
    }
    stage('Staging') {
      when { allOf { expression { params.PUBLISH }; not { changeRequest() }; branch 'main' } }
      steps { sshagent(credentials: ['gearhub-staging-ssh']) { sh 'bash scripts/remote-deploy.sh staging' } }
    }
    stage('Release approval') {
      when { allOf { expression { params.PUBLISH }; not { changeRequest() }; buildingTag() } }
      steps { input message: 'Promote the tested commit images to demo?', submitter: 'gearhub-release' }
    }
    stage('Demo release') {
      when { allOf { expression { params.PUBLISH }; not { changeRequest() }; buildingTag() } }
      steps { sshagent(credentials: ['gearhub-demo-ssh']) { sh 'bash scripts/remote-deploy.sh demo' } }
    }
  }
  post {
    always {
      junit allowEmptyResults: true, testResults: 'backend/target/*-reports/TEST-*.xml'
      archiveArtifacts allowEmptyArchive: true, artifacts: 'backend/target/site/jacoco/**,frontend/playwright-report/**,frontend/test-results/**,ci-app.log'
    }
  }
}
