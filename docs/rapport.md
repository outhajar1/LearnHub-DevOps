# Rapport technique — LearnHub

## Architecture et parcours des données

Le navigateur charge l’application React compilée par Vite. Nginx distribue les fichiers statiques et transmet les requêtes /api à Spring MVC. Les contrôleurs valident les entrées, LearnHubService applique les règles métier dans une transaction et les repositories Spring Data JPA accèdent à PostgreSQL. La sérialisation a lieu après la transaction avec open-in-view désactivé. Les prérequis sont fournis en écriture afin d’éviter les références récursives.

```mermaid
erDiagram
    CATEGORY ||--o{ COURSE : regroupe
    COURSE }o--o{ COURSE : requiert
    LEARNER ||--o{ ENROLLMENT : effectue
    COURSE ||--o{ ENROLLMENT : concerne
    CATEGORY {
        bigint id PK
        varchar name UK
        varchar description
    }
    COURSE {
        bigint id PK
        varchar title
        varchar description
        varchar level
        bigint category_id FK
    }
    LEARNER {
        bigint id PK
        varchar full_name
        varchar email UK
        int points
    }
    ENROLLMENT {
        bigint id PK
        bigint course_id FK
        bigint learner_id FK
        int progress
        varchar status
        date enrolled_at
    }
```

La table course_prerequisites contient les liens entre cours. Le couple apprenant et cours est unique. Une inscription débute à 0 %. Le statut devient COMPLETED à 100 % et redevient ACTIVE en dessous. Chaque prérequis doit être terminé avant l’inscription. Une suppression de catégorie en cours d’utilisation renvoie 409. Hibernate met le schéma à jour au démarrage. Pour une exploitation en production, prévoir des migrations versionnées, un contrôle d’accès et un plan de sauvegarde testé sur une copie.

## Contrat REST

Le préfixe commun est /api. Les trois premières ressources acceptent GET et POST sur la collection puis GET, PUT et DELETE sur /{id}. La réponse de succès est HTTP 200. La collection Postman contient les corps complets et extrait automatiquement les identifiants.

| Ressource | Corps ou paramètres |
|---|---|
| /categories | name obligatoire, description facultative |
| /courses | title, level parmi BEGINNER, INTERMEDIATE et ADVANCED, category avec id, description et prerequisites facultatifs |
| /learners | fullName, email, points positif ou nul |
| /enrollments | POST avec learnerId et courseId en paramètres, GET avec filtre learnerId facultatif |
| /enrollments/{id} | GET ou DELETE |
| /enrollments/{id}/progress | PATCH avec value entre 0 et 100 inclus |

Pour les cours, utiliser un filtre à la fois. La priorité est title puis level puis categoryId. Exemple de création après lecture de l’identifiant de catégorie et du cours préalable dans la base de démonstration.

```json
{"title":"Orchestration","level":"ADVANCED","category":{"id":1},"prerequisites":[{"id":2}]}
```

L’omission de prerequisites lors d’une mise à jour conserve la liste précédente. Une liste vide la supprime. Un identifiant de ressource absent produit 404, une donnée invalide 400 et une inscription en double ou un prérequis manquant 409.

## Stratégie de validation

1. Les tests Mockito isolent le service et vérifient les interactions avec les repositories. Les tests MVC contrôlent les routes sans démarrer PostgreSQL.
2. Les tests HTTP lancent Spring sur un port aléatoire et PostgreSQL 16 dans Testcontainers. Ils vérifient la persistance, les erreurs et le déblocage d’un cours après validation du précédent.
3. JaCoCo contrôle le ratio de lignes exécutées à la phase verify. Le seuil est 70 %. Le rapport HTML se trouve dans target/site/jacoco/index.html.
4. Newman utilise un identifiant aléatoire pour chaque exécution et efface uniquement les objets qu’il crée. Playwright pilote Chrome avec une catégorie unique. Exécuter ces scénarios sur la pile de démonstration.
5. Les Dockerfiles séparent compilation et exécution. Le conteneur Java s’exécute sous l’UID 10001. Les tests nécessitant Docker sont lancés avant la construction des images dans la CI. Le socket Docker reste hors des images applicatives.
6. Trivy inspecte les dépendances des deux images. Le workflow conserve les rapports JSON et bloque la publication en présence d’une vulnérabilité critique avec correctif connu. Consulter aussi les alertes sans correctif.

## Incidents reproduits et corrigés

**Connexion JDBC refusée.** Le journal Surefire initial montre SQLState 08001 sur 172.17.0.1:55409 après le démarrage de PostgreSQL. Le port est attribué dynamiquement. Un conteneur Maven lancé via le socket Docker Desktop doit joindre le port publié sur host.docker.internal. Le script verify.ps1 configure cette adresse et l’API Docker 1.44, car Docker 29 refusait également le client par défaut avec HTTP 400. La connexion PostgreSQL réelle et les deux tests HTTP confirment la correction. Aucun dialecte forcé ni base embarquée.

**Formulaire sans effet.** Les lectures fonctionnaient derrière Nginx. Le navigateur envoyait une origine différente du Host transmis à Spring pour les écritures. Le proxy préserve désormais le Host et son port. Le test Chrome vérifie aussi la persistance après rechargement.

**Configuration Kubernetes.** Les anciens manifestes proposaient deux méthodes concurrentes de déploiement PostgreSQL. La version active utilise un StatefulSet, un PVC de 2 Gi, un ConfigMap et un Secret créé à la première installation. La sonde de démarrage laisse au processus Java le temps de démarrer avant les contrôles de vivacité.

## Scénario de soutenance

Créer une catégorie, un cours et un apprenant. Inscrire l’apprenant puis régler sa progression à 100 %. Recharger la page, montrer le statut et les statistiques. Tenter une deuxième inscription et expliquer la réponse 409. Dans Prometheus, interroger `up{job="learnhub"}`. Grafana présente la disponibilité, le débit HTTP, la mémoire du tas et les connexions actives. Attendre deux collectes pour le débit.

Pour démontrer la persistance, relever l’identifiant d’une catégorie de démonstration, redémarrer seulement db dans le projet learnhub-demo puis relire la catégorie. Supprimer les données de démonstration en commençant par les inscriptions.

```powershell
docker compose --env-file .env.demo -p learnhub-demo restart db
kubectl --context minikube -n learnhub-ns get pods,pvc
kubectl --context minikube -n learnhub-ns scale deployment/learnhub-api --replicas=3
kubectl --context minikube -n learnhub-ns rollout status deployment/learnhub-api
kubectl --context minikube -n learnhub-ns scale deployment/learnhub-api --replicas=2
kubectl --context minikube -n learnhub-ns rollout history deployment/learnhub-api
```

En cas de panne, examiner les événements avec kubectl describe pod et les journaux du conteneur concerné. Contrôler les endpoints du Service, les ports et les sondes. Pour revenir à une révision connue après un déploiement défaillant, utiliser rollout undo sur le Deployment puis vérifier rollout status. Cette opération ne restaure pas le schéma PostgreSQL.

## Travail collectif

Créer des branches fonctionnelles depuis develop, faire relire les demandes de fusion par les coéquipiers puis intégrer vers main. Joindre les liens des trois revues réelles, la trace d’un éventuel conflit résolu, l’exécution Actions et les références GHCR. Les rapports locaux ne prouvent pas ces actions distantes.

## Mise à jour progressive et disponibilité

Lors du premier remplacement des répliques, une requête envoyée par le proxy du Service web a reçu HTTP 502 pendant l’arrêt d’un ancien pod. Une seconde lecture a réussi. Le manifeste attend désormais cinq secondes de disponibilité avant de compter une nouvelle réplique, autorise une seule réplique temporaire supplémentaire et conserve au moins deux répliques disponibles. Le crochet preStop attend dix secondes pour laisser aux points de terminaison le temps de se mettre à jour. Les sondes de lecture répétées depuis le pod web contrôlent le trajet Nginx → Service api → Spring → PostgreSQL pendant le déploiement.

Sur la capture Grafana, les deux interruptions correspondent aux remplacements de l’unique conteneur API de la pile Compose. La courbe de disponibilité mesure cette pile indépendamment des deux répliques Kubernetes.
