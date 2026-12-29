# LearnHub — Plateforme de formation en ligne

Projet DevOps Info5 UPF. LearnHub permet de gérer les catégories, les cours, les apprenants et leur progression. Le dossier [technique](docs/rapport.md) décrit le modèle de données, les incidents et la procédure de démonstration. Les [résultats](docs/validation.md) distinguent les contrôles locaux des opérations distantes.

## Démonstration Windows

Depuis la racine, avec PowerShell 7, Docker Desktop démarré en mode Linux, Node.js 22 et npm disponibles, exécuter les commandes suivantes. Le premier lancement télécharge les dépendances. Le script de test utilise le socket Docker local, à réserver à du code de confiance.

```powershell
./scripts/verify.ps1
./scripts/demo.ps1
Set-Location frontend
npm.cmd ci
npm.cmd run build
npx.cmd playwright test
Set-Location ..
```

Le test navigateur nécessite Google Chrome. Le script de démonstration crée au premier lancement un fichier local privé .env.demo. Conserver ce fichier avec le volume correspondant. Il utilise le projet Compose learnhub-demo, distinct de la pile historique learnhub. Une réinitialisation du mot de passe dans le fichier ne change pas celui d’une base déjà initialisée.

| Service de démonstration | Accès |
|---|---|
| Application React | [localhost:5174](http://127.0.0.1:5174) |
| Documentation interactive | [Swagger UI](http://127.0.0.1:18080/swagger-ui.html) |
| État et mesures | [Santé](http://127.0.0.1:18080/actuator/health) · [Prometheus](http://127.0.0.1:18080/actuator/prometheus) |
| PostgreSQL | 127.0.0.1 sur le port 15432 |
| Collecte | [Cibles Prometheus](http://127.0.0.1:9090/targets) |
| Tableau de bord | [Grafana LearnHub](http://127.0.0.1:3001/d/learnhub/learnhub) |

```powershell
docker compose --env-file .env.demo -p learnhub-demo ps
docker compose --env-file .env.demo -p learnhub-demo logs --tail 50 api
docker compose --env-file .env.demo -p learnhub-demo stop
docker compose --env-file .env.demo -p learnhub-demo start
```

Ne pas supprimer les volumes. Pour une autre instance, adapter les ports et le nom du projet. Sans le script, Compose utilise par défaut les ports 8080 et 5432. Fournir POSTGRES_PASSWORD avant de créer une base. Les services sont destinés à une démonstration locale sans authentification applicative. Grafana propose une consultation anonyme en lecture seule.

## Développement

Le pom.xml racine et src/ constituent le backend actif. Java 21, Maven 3.9 et Docker sont nécessaires pour lancer directement `mvn clean verify`. Avec Docker 29 et ce client Testcontainers, définir `$env:JAVA_TOOL_OPTIONS='-Dapi.version=1.44'` dans la session de test. Pour Maven exécuté sur l’hôte, laisser Testcontainers détecter l’hôte. Le script Windows gère le cas différent de Maven exécuté dans Docker Desktop.

Configurer SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME et SPRING_DATASOURCE_PASSWORD pour une base de développement, puis lancer `mvn spring-boot:run`. Dans frontend, `npm ci` puis `npm run dev` démarrent Vite sur 5173 avec un proxy vers 8080. En production locale, Nginx transmet /api à Spring. VITE_API_URL permet une surcharge lors de la compilation.

## Minikube

Après la construction des deux images par le script de démonstration, utiliser le profil minikube et le contexte du même nom.

```powershell
minikube start --driver=docker
minikube image load postgres:16-alpine
./scripts/minikube.ps1
kubectl --context minikube -n learnhub-ns get pods,svc,pvc
kubectl --context minikube -n learnhub-ns port-forward service/learnhub-web 8181:80
```

Ouvrir [le site Kubernetes](http://127.0.0.1:8181). Le script génère un Secret uniquement s’il est absent. Ne pas appliquer le modèle secret.yaml.example. La base Minikube est indépendante de Compose. Prometheus et Grafana surveillent la pile Compose.

## Livraison

Le [workflow](.github/workflows/ci-cd.yml) vérifie les changements sur main, develop et les demandes de fusion. Les images validées sont publiées sur GHCR avec le SHA du commit uniquement après un push sur main. Le déploiement Minikube reste local. Conserver les exemples de configuration sans identifiants réels. Exclure du dépôt les sauvegardes SQL, fichiers privés, sorties de compilation et anciennes variantes locales backend/ et k8s/.

## Archive de remise

Après `./scripts/verify.ps1`, exécuter `./scripts/package.ps1` depuis le dépôt Git sous PowerShell 7. Le script produit une archive horodatée et une empreinte SHA-256. Dans cette archive, ouvrir docs/coverage/index.html pour consulter la couverture par classe. Les fichiers privés de connexion, les volumes et les sauvegardes de données ne sont pas nécessaires pour corriger le projet.

## Soutenance

- [Présentation PowerPoint](docs/presentation/LearnHub_DevOps_Presentation.pptx)
- [Script oral avec questions du jury](docs/presentation/Script_Oral_LearnHub.docx)
- [Captures et légendes](docs/presentation/evidence/README.md)
- [Exécution GitHub Actions sur main](https://github.com/outhajar1/LearnHub-DevOps/actions/runs/52562926739)

Le workflow construit le projet Maven à la racine. Sur le commit fc11978, le job verify a exécuté les tests, téléversé les rapports et publié les deux images Linux amd64 sur GHCR. Le tag complet correspond au SHA du commit. Les noms de paquets sont ghcr.io/outhajar1/learnhub-devops-api et ghcr.io/outhajar1/learnhub-devops-web. Le déploiement sur Minikube reste indépendant du registre.
`./scripts/verify-delivery.ps1` vérifie les sections du script, les sources des diapositives, les liens locaux et les empreintes SHA-256 des captures intégrées dans le PowerPoint.
