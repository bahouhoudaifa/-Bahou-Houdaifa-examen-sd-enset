# Examen Systèmes Distribués Agentiques

POC de gestion des bénéficiaires et des virements. Java 17, Spring Boot, Spring Cloud, Axon Framework et Axon Server, H2, MCP et Angular. Services Spring construits dans un réacteur Maven.

## Exécuter

Prérequis : Java 17, Maven 3.9, Node 24 et Docker avec le plugin Compose.

```powershell
mvn -B verify
Set-Location frontend
npm ci
npm run build
Set-Location ..
docker compose config --quiet
docker compose up --build -d
pwsh -File scripts/smoke.ps1
```

Ouvrir http://localhost:4200 (Angular), http://localhost:8761 (Eureka) et http://localhost:8024 (Axon Server). La Gateway est disponible sur http://localhost:8080. Arrêter avec `docker compose down`. Les volumes nommés conservent les événements Axon et les projections H2.

## Démonstration

1. Créer un bénéficiaire avec un RIB de 24 chiffres. Le format est simulé.
2. Créer un virement de 150 DH. Le solde simulé est de 10 000 DH par compte.
3. Actualiser pour attendre les projections asynchrones, puis exécuter le virement PENDING. EXECUTED, REJECTED et CANCELED sont terminaux.
4. Demander « Liste des bénéficiaires et des virements » au chatbot. Le mode local appelle les deux outils MCP. Le mode modèle s'active avec OPENAI_API_KEY et OPENAI_MODEL. Utiliser uniquement des données fictives pour ce POC.
5. Tester un RIB court, 100 DH, 10 001 DH et une transition depuis un état terminal. Les tests Axon couvrent ces règles.

## Services

| Service | Rôle |
| --- | --- |
| discovery-service | Eureka |
| config-service | Configuration centralisée avec le dépôt natif de fichiers |
| gateway-service | Gateway WebFlux et routage Eureka |
| beneficiary-service | Commandes Axon, projections H2, REST et MCP |
| transfer-service | Commandes Axon, projections H2, REST et MCP |
| chat-bot-service | Réponse locale ou modèle avec les outils MCP métier |

La CI exécute Maven, le build Angular et la validation Compose. Un lancement manuel déploie la stack sur le runner, lance le scénario HTTP et la retire en fin de job. Voir le rapport pour les diagrammes, la sécurité proposée et les résultats observés.
