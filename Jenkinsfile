pipeline {
  agent { label 'ubuntu' }
  options { timestamps(); disableConcurrentBuilds() }
  environment {
    IMAGE_NAME = "college-event-management"
    APP_DIR = "/opt/college-event-management"
    EC2_USER = "${params.EC2_USER ?: 'ubuntu'}"
  }
  parameters {
    string(name: 'DOCKERHUB_USER', defaultValue: 'YOUR_DOCKERHUB_USERNAME', description: 'Docker Hub namespace; publishing is optional')
    string(name: 'EC2_HOST', defaultValue: 'YOUR_EC2_PUBLIC_DNS', description: 'EC2 public DNS or IP')
    string(name: 'EC2_USER', defaultValue: 'ubuntu', description: 'ubuntu or ec2-user')
    booleanParam(name: 'PUBLISH_IMAGES', defaultValue: false, description: 'Push versioned images to Docker Hub')
    booleanParam(name: 'DEPLOY_TO_EC2', defaultValue: false, description: 'Deploy application to AWS EC2'
)
  
  }
  stages {
    stage('1. Checkout') { steps { checkout scm } }
    stage('2. Resolve dependencies') {
      steps { dir('backend') { sh 'mvn -B dependency:go-offline' } }
    }
    stage('3. Compile') {
      steps { dir('backend') { sh 'mvn -B clean package -DskipTests' } }
    }
    stage('4. Test') {
      steps {
        dir('backend') { sh 'mvn -B test' }
        sh '''
          for f in frontend/public/js/*.js; do
            node --check "$f"
          done
        '''
      }
    }
    stage('5. Build Docker images') {
      steps {
        sh 'docker build -t college-events-backend:${BUILD_NUMBER} ./backend'
        sh 'docker build -t college-events-frontend:${BUILD_NUMBER} ./frontend'
      }
    }
    stage('6. Publish versioned images (optional)') {
      when { expression { return params.PUBLISH_IMAGES } }
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
          sh '''
            echo "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin
            docker tag college-events-backend:${BUILD_NUMBER} "$DH_USER/college-events-backend:${BUILD_NUMBER}"
            docker tag college-events-frontend:${BUILD_NUMBER} "$DH_USER/college-events-frontend:${BUILD_NUMBER}"
            docker push "$DH_USER/college-events-backend:${BUILD_NUMBER}"
            docker push "$DH_USER/college-events-frontend:${BUILD_NUMBER}"
            docker logout
          '''
        }
      }
    }
    stage('7. Deploy to EC2') {
      when {
        expression {
            return params.DEPLOY_TO_EC2
        }
    }

      steps {
        sshagent(credentials: ['ec2-ssh-key']) {
          sh '''
            test "$EC2_HOST" != "YOUR_EC2_PUBLIC_DNS"
            ssh -o StrictHostKeyChecking=accept-new "$EC2_USER@$EC2_HOST" "mkdir -p $APP_DIR"
            tar --exclude=.git --exclude=.env -czf deploy.tar.gz docker-compose.yml database backend frontend
            scp -o StrictHostKeyChecking=accept-new deploy.tar.gz "$EC2_USER@$EC2_HOST:$APP_DIR/deploy.tar.gz"
            ssh -o StrictHostKeyChecking=accept-new "$EC2_USER@$EC2_HOST" "cd $APP_DIR && tar -xzf deploy.tar.gz && docker compose up -d --build"
          '''
        }
      }
    }
    stage('8. Health check') {
      when {
        expression {
            return params.DEPLOY_TO_EC2
        }
    }

      
      steps {
        sshagent(credentials: ['ec2-ssh-key']) {
          sh '''
            ssh -o StrictHostKeyChecking=accept-new "$EC2_USER@$EC2_HOST" '
              for i in $(seq 1 30); do
                if curl -fsS http://127.0.0.1:8080/api/health; then exit 0; fi
                sleep 5
              done
              echo "Health check failed"; docker compose -f /opt/college-event-management/docker-compose.yml logs --tail=100
              exit 1
            '
          '''
        }
      }
    }
  }
  post {
    success { echo 'Build, tests and deployment completed successfully.' }
    failure { echo 'Pipeline failed. Deployment is blocked when a prior stage fails; inspect stage logs.' }
    always { archiveArtifacts artifacts: 'backend/target/surefire-reports/*.xml', allowEmptyArchive: true }
  }
}
