# Projet DevOps — Gestion des Projets

**Étudiant :** Rayen Ben Chtila — **Classe :** 4SSA1 — **A.U :** 2026-2027
**Module :** DevOps (ESPRIT) — Travail individuel

Chaîne DevOps complète autour d'une application **Spring Boot + Angular + MySQL**, du code source jusqu'à la livraison continue et la supervision.

---

## 1. Architecture

```
 Développeur ──git push──► GitHub
                              │  (pollSCM toutes les 5 min)
                              ▼
                 ┌──────── Jenkins (VM Ubuntu / Vagrant 192.168.33.10) ────────┐
                 │ Maven clean/compile → Tests JUnit+Mockito → JaCoCo           │
                 │ → SonarQube + Quality Gate → JAR                             │
                 │ → docker build → compose up → health check → Minikube → Hub  │
                 └──────────────────────────────────────────────────────────────┘
                              │                                   │
                              ▼                                   ▼
            docker compose (VM)                           Docker Hub
   ┌──────────┬──────────┬──────────┬────────────┬─────────┐
   │ Angular  │ Spring   │ MySQL 8  │ Prometheus │ Grafana │
   │ (nginx)  │ Boot API │          │  scrape    │ tableau │
   │ :4200    │ :8089    │ :3307    │  :9090     │ :3000   │
   └──────────┴──────────┴──────────┴────────────┴─────────┘
```

| Outil | Rôle dans le projet |
|---|---|
| **Vagrant + Ubuntu** | VM reproductible qui héberge Jenkins, SonarQube et Docker |
| **Git / GitHub** | Gestion du code source, déclenche le pipeline |
| **Maven** | Build : `clean`, `compile`, `verify`, `package` |
| **JUnit 5 + Mockito + H2** | 87 tests unitaires (services, contrôleurs, repositories) |
| **JaCoCo** | Couverture de code (≈ 97 % des lignes), envoyée à SonarQube |
| **SonarQube** | Analyse statique de la qualité + Quality Gate bloquant |
| **Jenkins** | Pipeline CI/CD déclaratif (`Jenkinsfile` dans le dépôt) |
| **Docker / Docker Compose** | Images backend + frontend, déploiement de toute la stack |
| **Docker Hub** | Registre des images |
| **Kubernetes (Minikube)** | Orchestration : MySQL, Spring (2 replicas + HPA), Angular |
| **Prometheus + Grafana** | Monitoring continu (Actuator / Micrometer) |

## 2. Respect de l'énoncé

| # | Exigence | Réalisation |
|---|---|---|
| 1-2 | Récupérer le projet Spring et le faire tourner | Backend Spring Boot 4 (Java 17) + frontend Angular |
| 3 | Commandes Maven en ligne de commande | `mvn clean / compile / verify / package` (voir §4) |
| 4 | Commiter sur Git | Ce dépôt |
| 5 | Lancer Sonar | Stage `SonarQube` + `Quality Gate` |
| 6 | Jenkins automatise les tâches | `Jenkinsfile` (12 stages) |
| 7 | Livraison continue Docker (Spring, MySQL) | `backend/Dockerfile`, `docker-compose.yml`, push Docker Hub |
| 8 | Grafana pour le monitoring | `monitoring/` : Prometheus + dashboard Grafana provisionné |
| — | Kubernetes (chapitre 5, évaluation) | `k8s/` + stage *Déploiement Kubernetes (Minikube)* |
| a | Nom du repo `classe-nomEtudiant` | `4SSA1-RayenBenChtila` |
| b | Nom d'image `nomprenom-classe-nomProjet` | `rayenbenchtila-4ssa1-gestionprojets` (Docker impose les minuscules) |

**Améliorations réalisées :** Angular conteneurisé (nginx), déclenchement automatique (pollSCM), vérification post-déploiement (health check), conteneur non-root, rapport JaCoCo archivé dans Jenkins.

## 3. Pipeline Jenkins

`Récupération du code → Nettoyage → Compilation → Tests unitaires + JaCoCo → SonarQube → Quality Gate → Génération du JAR → Build images Docker → Déploiement (docker compose) → Vérification du déploiement → Déploiement Kubernetes (Minikube) → Push Docker Hub`

Prérequis Jenkins :
- Serveur SonarQube nommé `SonarQube` (Administrer Jenkins → System) + webhook SonarQube → `http://<jenkins>:8080/sonarqube-webhook/`
- Credential `dockerhub` (type *Username with password* : utilisateur Docker Hub + access token)
- L'utilisateur `jenkins` dans le groupe `docker`

## 4. Lancer en local

```bash
# Backend (MySQL local requis)
cd backend
mvn clean install        # compile + tests + JaCoCo + JAR
mvn spring-boot:run      # http://localhost:8080/entreprise/all

# Frontend (proxy /api -> localhost:8080)
cd frontend
npm install
ng serve -o              # http://localhost:4200
```

Toute la stack avec Docker :

```bash
cd backend && mvn package -DskipTests && cd ..
docker compose up -d --build
```

| Service | URL (VM) |
|---|---|
| Application Angular | http://192.168.33.10:4200 |
| API Spring Boot | http://192.168.33.10:8089/entreprise/all |
| Métriques | http://192.168.33.10:8089/actuator/prometheus |
| Prometheus | http://192.168.33.10:9090 |
| Grafana (admin / admin) | http://192.168.33.10:3000 → dossier *DevOps 4SSA1* |
| SonarQube | http://192.168.33.10:9000 |
| Jenkins | http://192.168.33.10:8080 |
| Application sur Kubernetes | http://192.168.33.10:30420 |
| API sur Kubernetes | http://192.168.33.10:30089/entreprise/all |

## 5. Monitoring

Spring Boot expose `/actuator/prometheus` (Actuator + Micrometer). Prometheus le collecte toutes les 15 s (`monitoring/prometheus.yml`). Grafana est configuré automatiquement (datasource + dashboard dans `monitoring/grafana/`) et affiche : état de l'application, uptime, requêtes HTTP/s par endpoint, temps de réponse, erreurs 5xx, mémoire JVM, CPU, threads, GC et connexions à la base.

## 6. Structure

```
├── Jenkinsfile                 # Pipeline CI/CD
├── docker-compose.yml          # MySQL + Spring + Angular + Prometheus + Grafana
├── k8s/                        # Manifests Kubernetes (Minikube)
├── GUIDE_JURY.md               # Guide de soutenance chapitre par chapitre
├── backend/                    # API Spring Boot (Maven, Java 17)
│   ├── Dockerfile
│   ├── pom.xml                 # + Actuator, Prometheus, JaCoCo
│   └── src/test/               # 87 tests unitaires
├── frontend/                   # Angular 22
│   ├── Dockerfile              # build Node → nginx
│   └── nginx.conf              # /api -> backend
└── monitoring/
    ├── prometheus.yml
    └── grafana/                # datasource + dashboard provisionnés
```

## 7. API REST

| Ressource | Endpoints |
|---|---|
| `/entreprise` | `GET /all`, `GET /get/{id}`, `POST /add`, `PUT /update`, `DELETE /delete/{id}` |
| `/equipe` | idem + `PUT /assign-entreprise/{equipeId}/{entrepriseId}`, `PUT /assign-projet/{equipeId}/{projetId}` |
| `/projet` | `GET /all`, `GET /get/{id}`, `POST /add`, `PUT /update`, `DELETE /delete/{id}` |
| `/projet-detaille` | idem + `PUT /assign-projet/{pdId}/{projetId}` |

Base du projet fournie par l'enseignant (Alaa RAMI) — chaîne DevOps réalisée par Rayen Ben Chtila.
