# Guide de soutenance — Projet DevOps 4SSA1

**Rayen Ben Chtila** — Chaîne CI/CD complète : GitHub · Maven · Jenkins · SonarQube · Docker · Kubernetes · Prometheus · Grafana

---

## 1. Couverture du module, chapitre par chapitre

| Chapitre / Atelier | Ce qui est demandé | Où le montrer |
|---|---|---|
| **Ch.1 — L'approche DevOps** · Atelier 1 : installation de l'environnement | VM Ubuntu reproductible (Vagrant), outils DevOps installés | `E:\DevOps-Atelier1\Vagrantfile` (Ubuntu 22.04, IP 192.168.33.10, 7 Go RAM, 4 CPU) · `vagrant status` |
| **Ch.2 — Jenkins & Intégration Continue** · Ateliers 2, 3, 4 (Blue Ocean) | Installer Jenkins, créer des jobs, pipeline déclaratif, Blue Ocean | Jobs `MonPremierJob` (freestyle), `rayen_pipeline` (pipeline simple), `Springboot` (pipeline SCM du projet), vue Blue Ocean |
| **Ch.3 — Docker & Livraison continue** · Atelier 4 | Dockerfile, Docker Compose Spring + MySQL, build + push dans Jenkins | `backend/Dockerfile`, `frontend/Dockerfile`, `docker-compose.yml`, stages *Build images Docker*, *Déploiement*, *Push Docker Hub* |
| **Ch.4 — Qualité du code (SonarQube)** · Atelier 5 | Tests, SonarQube en conteneur, intégration Jenkins, Quality Gate | 86 tests JUnit/Mockito, JaCoCo (~97 %), stages *SonarQube* + *Quality Gate* |
| **Ch.5 — Orchestration (Kubernetes)** · Atelier 7 | Cluster Minikube (driver Docker), architecture control plane / worker, déploiement | `k8s/` (namespace, MySQL + PVC + Secret, backend 2 replicas + HPA, frontend), stage *Déploiement Kubernetes (Minikube)* |
| **Projet — Monitoring** | Prometheus + Grafana | `monitoring/`, Grafana dossier *DevOps 4SSA1* |

## 2. Le pipeline (job `Springboot`, Jenkinsfile dans le dépôt)

1. **Récupération du code** — checkout GitHub (`pollSCM` toutes les 5 min = déclenchement automatique)
2. **Nettoyage** — `mvn clean`
3. **Compilation** — `mvn compile`
4. **Tests unitaires + JaCoCo** — `mvn verify` : 86 tests, rapport de couverture
5. **SonarQube** — analyse statique + import couverture
6. **Quality Gate** — bloque le pipeline si la qualité est insuffisante
7. **Génération du JAR** — `mvn package`, JAR archivé
8. **Build images Docker** — backend (JRE 17 alpine, non-root) + frontend (Node → Nginx)
9. **Déploiement (docker compose)** — MySQL, Spring, Angular, Prometheus, Grafana
10. **Vérification du déploiement** — health check `/actuator/health`
11. **Déploiement Kubernetes (Minikube)** — images chargées dans Minikube, `kubectl apply`, rollout
12. **Push Docker Hub** — images taguées `numéro de build` + `latest`

## 3. URLs de démonstration (VM 192.168.33.10)

| Service | URL |
|---|---|
| Jenkins | http://192.168.33.10:8080 → job `Springboot` (Blue Ocean : `/blue`) |
| SonarQube | http://192.168.33.10:9000 → projet *4SSA1 - Rayen Ben Chtila - Gestion des Projets* |
| Application (Docker Compose) | http://192.168.33.10:4200 |
| API (Docker Compose) | http://192.168.33.10:8089/entreprise/all |
| Application (Kubernetes) | http://192.168.33.10:30420 |
| API (Kubernetes) | http://192.168.33.10:30089/entreprise/all |
| Métriques Spring | http://192.168.33.10:8089/actuator/prometheus |
| Prometheus | http://192.168.33.10:9090 → *Status › Targets* |
| Grafana | http://192.168.33.10:3000 (admin / admin) → *DevOps 4SSA1* |
| Docker Hub | https://hub.docker.com/u/rayen2003docker |

## 4. Scénario de démo (10 minutes)

1. **Architecture** (1 min) — montrer le schéma du README.
2. **Git** (1 min) — historique des commits sur GitHub, un commit = une étape.
3. **Déclencher le pipeline** (1 min) — modifier un fichier, `git push`, ou *Lancer un build* → ouvrir Blue Ocean.
4. **Pendant le build** — expliquer chaque stage (§2).
5. **SonarQube** (1 min) — Quality Gate *Passed*, couverture, bugs/code smells.
6. **Docker** (1 min) — `docker ps` sur la VM : 5 conteneurs + SonarQube ; image sur Docker Hub.
7. **Application** (1 min) — ajouter une entreprise dans Angular (port 4200), la voir via l'API.
8. **Kubernetes** (2 min) — sur la VM :
   ```bash
   sudo -u jenkins -H kubectl get nodes
   sudo -u jenkins -H kubectl get pods -n kube-system        # control plane : etcd, apiserver, scheduler, controller-manager
   sudo -u jenkins -H kubectl get all,pvc,hpa -n gestionprojets
   ```
   Ouvrir l'appli sur le port 30420.
9. **Monitoring** (1 min) — Prometheus *Targets* UP, dashboard Grafana (requêtes, mémoire JVM, CPU).

## 5. Questions probables du jury

**C'est quoi DevOps ?** Une culture + des pratiques qui rapprochent développement et exploitation pour livrer plus vite et plus sûrement, grâce à l'automatisation (CI/CD), la mesure (monitoring) et le partage.

**CI vs Livraison continue vs Déploiement continu ?** CI : chaque commit est construit et testé automatiquement. Livraison continue : l'artefact est toujours prêt à être déployé (image Docker poussée). Déploiement continu : il est déployé automatiquement en production sans action manuelle. Ici le pipeline va jusqu'au déploiement automatique (Compose + Minikube).

**Pourquoi un Jenkinsfile dans le dépôt ?** *Pipeline as Code* : versionné avec le code, relu, reproductible.

**Test statique vs dynamique ?** Dynamique = on exécute le code (tests JUnit). Statique = on analyse le code sans l'exécuter (SonarQube).

**Qu'est-ce qu'un Quality Gate ?** Un ensemble de conditions (couverture, bugs, vulnérabilités, duplication) ; s'il échoue, le pipeline s'arrête (`abortPipeline: true`).

**Pourquoi JaCoCo ?** Il mesure la couverture des tests et produit `jacoco.xml` que SonarQube importe.

**Image vs conteneur ?** L'image est le modèle immuable (couches), le conteneur est une instance en cours d'exécution.

**Pourquoi Docker Compose ET Kubernetes ?** Compose : orchestration simple sur un seul hôte (dev/test). Kubernetes : orchestration de production — réplicas, auto-réparation, scaling (HPA), rolling updates.

**Architecture Kubernetes ?** Control plane : kube-apiserver (point d'entrée), etcd (base clé-valeur de l'état), kube-scheduler (place les pods), controller-manager (boucles de réconciliation). Worker : kubelet (lance les pods), kube-proxy (réseau des services), runtime de conteneurs. Avec Minikube, un seul nœud cumule les deux rôles et ce nœud est un conteneur Docker.

**Pod / Deployment / Service ?** Pod = plus petite unité (un ou plusieurs conteneurs). Deployment = maintient N réplicas et gère les mises à jour. Service = adresse stable + load balancing vers les pods (ici NodePort 30089/30420).

**Comment Spring trouve MySQL ?** Variables d'environnement (`SPRING_DATASOURCE_URL`) : `mysql:3306` = nom du service Compose / Kubernetes (DNS interne). Le mot de passe vient d'un Secret Kubernetes.

**Prometheus vs Grafana ?** Prometheus *collecte et stocke* les métriques (pull toutes les 15 s sur `/actuator/prometheus`), Grafana les *visualise*.

**Pourquoi le port 8089 ?** Jenkins occupe déjà 8080 sur la VM.

**Pourquoi des tests avec H2 ?** Les tests tournent dans Jenkins sans dépendre d'un MySQL : rapides et isolés.

## 6. Avant le passage — checklist

- [ ] Vérifier l'espace libre sur E: (le disque de la VM est dans `E:\VirtualBox VMs`)
- [ ] `cd E:\DevOps-Atelier1` puis `vagrant up`
- [ ] Démarrer la VM au moins 15 min avant le passage : Jenkins (8080), SonarQube (9000), conteneurs et Minikube redémarrent seuls
- [ ] Vérifier que le dernier build `Springboot` est vert
- [ ] Ouvrir les onglets du §3 à l'avance
