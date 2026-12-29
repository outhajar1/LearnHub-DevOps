# Captures de la soutenance

Les captures de commandes montrent des extraits des sorties réelles ouverts dans Chrome. La mise en forme change la taille des caractères et le contraste. Les pages web proviennent des services locaux et de GitHub.

4. [Le tableau de bord React](react.png) — Le menu de gauche donne accès aux cours, aux catégories, aux apprenants et aux inscriptions.
5. [Le contrat REST de Spring Boot](api.png) — Swagger affiche les opérations disponibles sur les apprenants, dont la lecture et la modification par identifiant.
7. [Les 43 tests Maven réussissent](maven.png) — Maven termine la vérification sans échec, sans erreur et sans test ignoré.
8. [Testcontainers démarre PostgreSQL 16](integration.png) — Le journal montre le démarrage du conteneur, l’adresse JDBC et les deux tests d’intégration réussis.
9. [Le rapport JaCoCo distingue lignes et instructions](jacoco.png) — Le total indique 12 lignes manquées sur 254. La colonne de gauche mesure les instructions.
10. [La couverture des lignes atteint 95,28 %](coverage.png) — JaCoCo compte 242 lignes exécutées sur 254. Maven exige 70 % de couverture.
11. [Newman valide 31 assertions](newman.png) — Newman exécute 23 requêtes de la collection Postman. La colonne des échecs reste à zéro.
12. [Chrome vérifie le cycle CRUD](chrome.png) — Playwright confirme la création, la modification, la relecture après actualisation et la suppression d’une catégorie.
13. [Docker Compose réunit cinq services](docker.png) — Docker confirme la santé de l’API et de PostgreSQL. Les cinq conteneurs sont actifs.
14. [Minikube maintient deux répliques de l’API](kube.png) — Les quatre pods sont prêts. Les Services donnent une adresse stable à l’API, à l’interface et à PostgreSQL.
16. [GitHub Actions valide la livraison sur main](github.png) — L’exécution nº 3 du commit fc11978 affiche le statut Success et un artefact de vérification.
17. [Trivy analyse les deux images applicatives](trivy.png) — Trivy ne détecte aucune vulnérabilité haute ou critique dans le système de l’API, le JAR et l’image web.
18. [Prometheus collecte les métriques de l’API](prometheus.png) — Le statut UP confirme que Prometheus a pu lire les mesures exposées par Spring Boot.
19. [Grafana montre les interruptions de collecte](grafana.png) — En haut à gauche, le signal descend à zéro pendant les remplacements de l’API Compose, puis revient à un.
