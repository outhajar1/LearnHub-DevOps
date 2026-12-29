# Procès-verbal de validation locale

Exécution du 29 décembre 2026 sous Windows avec Docker Desktop 29.0.1, Maven 3.9.9, Java 21, Spring Boot 4.2.1 et PostgreSQL 16. Le périmètre correspond aux indications du projet et aux demandes de son auteur. Aucune grille officielle de notation n’était jointe.

| Contrôle | Résultat constaté | Preuve |
|---|---|---|
| Maven clean verify | 43 réussites, 0 échec, 0 erreur, 0 ignoré. 21 tests du service, 20 MVC, 2 HTTP avec Testcontainers | [Sortie Maven](evidence/maven.txt) |
| JaCoCo | 242/254 lignes (95,28 %), 51/64 branches (79,69 %), 875/937 instructions (93,38 %) | [Compteur global](evidence/coverage.txt) |
| Interface | Compilation Vite réussie, npm audit sans alerte lors du contrôle | [Sortie npm](evidence/frontend.txt) |
| Newman | 23 requêtes et 31 assertions réussies | [Synthèse](evidence/newman.txt) · [JUnit XML](evidence/newman.xml) |
| Chrome | 2 scénarios réussis sur la pile Compose | [Résultats](evidence/playwright.txt) |
| Docker Compose | Cinq services actifs, API et base saines | [État](evidence/compose.txt) |
| Minikube | Deux répliques de l’API, une interface, un PostgreSQL avec PVC | [État après déploiement](evidence/minikube.txt) |
| Surveillance | API UP, cible Prometheus up, quatre panneaux Grafana | [Lecture des API](evidence/observability.json) |
| Trivy | Zéro vulnérabilité haute ou critique détectée pour les deux images applicatives finales | [API](evidence/trivy-api.txt) · [Web](evidence/trivy-web.txt) |

La vérification de persistance a utilisé une catégorie temporaire dans la base Compose isolée. Son identifiant et son nom ont été relus après redémarrage de PostgreSQL, puis l’enregistrement de test a été supprimé. Les volumes historiques n’ont pas été réinitialisés.

## Preuves visuelles

Le nom aléatoire visible ci-dessous identifie la catégorie créée et renommée par Chrome. Le test la supprime après la capture.

![Catégorie après modification et rechargement](evidence/category.png)

![Tableau de bord Grafana](evidence/grafana.png)

## Reproduction et limites

Les commandes du [guide](../README.md) relancent les tests. Pour renouveler les captures, définir CAPTURE_EVIDENCE à 1 avant le test Playwright sur une pile de démonstration sans données personnelles. Le script scripts/evidence.ps1 actualise les états Compose, Minikube et supervision. Pour reproduire les scans, exécuter depuis PowerShell avec Docker Desktop en mode Linux.

```powershell
foreach ($image in 'learnhub-api:1.0.5','learnhub-web:1.0.3') {
  docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -v learnhub-trivy:/root/.cache aquasec/trivy:latest image --scanners vuln --severity HIGH,CRITICAL --no-progress $image
}
```

Les résultats de sécurité dépendent des images et de la base de signatures du jour. Le périmètre du scan est limité aux deux images applicatives. Le contrôle Actionlint du workflow a renvoyé le code 0. Le [contrôle GitHub Actions sur develop](https://github.com/outhajar1/LearnHub-DevOps/actions/runs/52562268511) a réussi. La publication GHCR concerne main uniquement. Les revues entre étudiants et la résolution d’un conflit réel restent à documenter par l’équipe. Les préférences du profil sont locales au navigateur. Le projet ne comporte ni service d’envoi de courriels ni gestion de comptes authentifiés.

## Disponibilité Kubernetes

Après ajustement de la stratégie de remplacement, [120 lectures sur 120](evidence/rollout.txt) ont abouti depuis le pod Nginx, à une seconde d’intervalle. Le déploiement est ensuite passé à [trois répliques disponibles](evidence/scaling.txt) avant de revenir à deux répliques. Ce contrôle ponctuel ne constitue pas un test de charge.


## Calcul de la couverture

Après Maven verify, lancer `./scripts/coverage.ps1`. Le compteur LINE à la racine du rapport XML compte 242 lignes exécutées et 12 manquées. Le calcul donne 242 ÷ 254, soit 95,28 %. Additionner les lignes du CSV par classe compterait deux fois une ligne commune à CorsConfig et à sa classe anonyme. Le pourcentage de 93 % de la première colonne du rapport HTML concerne les instructions.
