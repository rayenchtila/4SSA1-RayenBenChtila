// Pipeline CI/CD - Projet DevOps 4SSA1 - Rayen Ben Chtila
// Git -> Maven -> Tests + JaCoCo -> SonarQube -> Quality Gate -> JAR
//     -> Images Docker -> Déploiement docker compose (MySQL, Spring, Angular, Prometheus, Grafana)
//     -> Push Docker Hub

pipeline {
    agent any

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    // Déclenchement automatique : Jenkins vérifie GitHub toutes les 5 minutes
    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        // Nom imposé : nomprenom-classe-nomprojet (Docker exige des minuscules)
        BACKEND_IMAGE  = 'rayenbenchtila-4ssa1-gestionprojets'
        FRONTEND_IMAGE = 'rayenbenchtila-4ssa1-gestionprojets-frontend'
        IMAGE_TAG      = "${BUILD_NUMBER}"
    }

    stages {

        stage('Récupération du code') {
            steps {
                checkout scm
                sh 'git log -1 --pretty="Commit: %h - %s (%an)"'
            }
        }

        stage('Nettoyage') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean'
                }
            }
        }

        stage('Compilation') {
            steps {
                dir('backend') {
                    sh 'mvn -B compile'
                }
            }
        }

        stage('Tests unitaires + JaCoCo') {
            steps {
                dir('backend') {
                    // verify = tests (JUnit/Mockito) + rapport de couverture JaCoCo
                    sh 'mvn -B verify'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'backend/target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'backend/target/site/jacoco/**',
                                     allowEmptyArchive: true
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        // projectKey et chemin JaCoCo sont définis dans pom.xml
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Génération du JAR') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Build images Docker') {
            steps {
                sh '''
                    docker build -t ${BACKEND_IMAGE}:${IMAGE_TAG} -t ${BACKEND_IMAGE}:latest backend
                    docker build -t ${FRONTEND_IMAGE}:${IMAGE_TAG} -t ${FRONTEND_IMAGE}:latest frontend
                    docker images | grep rayenbenchtila
                '''
            }
        }

        stage('Déploiement (docker compose)') {
            steps {
                // Lance MySQL + Spring + Angular + Prometheus + Grafana avec les images de ce build
                sh '''
                    docker compose up -d --no-build --remove-orphans
                    docker compose ps
                '''
            }
        }

        stage('Vérification du déploiement') {
            steps {
                // Attend que Spring Boot réponde (health check Actuator)
                sh '''
                    for i in $(seq 1 30); do
                        if curl -fs http://localhost:8089/actuator/health | grep -q UP; then
                            echo "Application UP"
                            curl -s http://localhost:8089/entreprise/all
                            exit 0
                        fi
                        echo "En attente du démarrage de Spring Boot ($i/30)..."
                        sleep 5
                    done
                    docker compose logs --tail=80 backend
                    exit 1
                '''
            }
        }

        stage('Déploiement Kubernetes (Minikube)') {
            steps {
                // Orchestration : MySQL + Spring (2 replicas, HPA) + Angular dans le namespace gestionprojets
                sh '''
                    minikube status >/dev/null 2>&1 || minikube start --driver=docker --memory=2200 --cpus=2 --addons=metrics-server
                    for IMG in ${BACKEND_IMAGE} ${FRONTEND_IMAGE}; do
                        minikube image load $IMG:${IMAGE_TAG}
                        minikube image load $IMG:latest
                    done
                    kubectl apply -f k8s/
                    kubectl -n gestionprojets set image deployment/backend  backend=${BACKEND_IMAGE}:${IMAGE_TAG}
                    kubectl -n gestionprojets set image deployment/frontend frontend=${FRONTEND_IMAGE}:${IMAGE_TAG}
                    kubectl -n gestionprojets rollout status deployment/mysql    --timeout=300s
                    kubectl -n gestionprojets rollout status deployment/backend  --timeout=400s
                    kubectl -n gestionprojets rollout status deployment/frontend --timeout=180s
                    kubectl -n gestionprojets get pods,svc,hpa -o wide
                    curl -fs http://$(minikube ip):30089/actuator/health | grep -q UP && echo "Kubernetes : application UP"
                '''
            }
        }

        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DOCKERHUB_USER',
                                                  passwordVariable: 'DOCKERHUB_TOKEN')]) {
                    sh '''
                        echo "$DOCKERHUB_TOKEN" | docker login -u "$DOCKERHUB_USER" --password-stdin
                        for IMG in ${BACKEND_IMAGE} ${FRONTEND_IMAGE}; do
                            docker tag $IMG:${IMAGE_TAG} $DOCKERHUB_USER/$IMG:${IMAGE_TAG}
                            docker tag $IMG:${IMAGE_TAG} $DOCKERHUB_USER/$IMG:latest
                            docker push $DOCKERHUB_USER/$IMG:${IMAGE_TAG}
                            docker push $DOCKERHUB_USER/$IMG:latest
                        done
                    '''
                }
            }
            post {
                always {
                    sh 'docker logout || true'
                }
            }
        }
    }

    post {
        success {
            echo """
            Pipeline réussi !
            Application : http://192.168.33.10:4200  (API : http://192.168.33.10:8089)
            Prometheus  : http://192.168.33.10:9090
            Grafana     : http://192.168.33.10:3000
            SonarQube   : http://192.168.33.10:9000
            Kubernetes  : http://192.168.33.10:30420 (Angular)  http://192.168.33.10:30089 (API)
            """
        }
        failure {
            echo 'Pipeline en échec : consulter les logs du stage en rouge.'
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
