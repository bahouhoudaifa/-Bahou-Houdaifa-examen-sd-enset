# Examen ENSET · Systèmes distribués agentiques

**Houdaifa Bahou** — POC de gestion des bénéficiaires et des virements, avec assistant conversationnel en lecture. Le [rapport PDF](rapport.pdf) contient les réponses par question, les diagrammes, les captures de test et la proposition de sécurité.

## 1. Lancer l’application

Démarrer Docker Desktop ou Docker Engine avec le plugin Docker Compose. Le premier lancement nécessite une connexion Internet pour télécharger les images et les dépendances. Java, Maven et Node sont fournis par les images lors du lancement avec Docker.

Depuis la racine du dépôt, dans le dossier qui contient `compose.yaml` :

```powershell
docker compose version
docker compose config --quiet
docker compose up --build --wait --wait-timeout 300
docker compose ps
```

Attendre que la commande se termine et que le frontend indique `healthy`. Au premier démarrage, Axon initialise son magasin d’événements et les services s’enregistrent auprès d’Eureka. Le contrôle de santé du frontend attend que les deux API de lecture répondent via la Gateway.

| Adresse | Accès |
| --- | --- |
| [localhost:4200](http://localhost:4200) | Interface Angular |
| [localhost:8761](http://localhost:8761) | Tableau de bord Eureka |
| [localhost:8024](http://localhost:8024) | Tableau de bord Axon Server |
| [localhost:8080/api/beneficiaries](http://localhost:8080/api/beneficiaries) | Liste JSON des bénéficiaires via la Gateway |
| [localhost:8080/api/transfers](http://localhost:8080/api/transfers) | Liste JSON des virements via la Gateway |

## 2. Démonstration dans le navigateur

1. Ouvrir l’interface Angular. Dans **Bénéficiaires**, saisir le nom `Test`, le prénom `Demo`, le RIB fictif `123456789012345678901234` et le type **Physique**. Cliquer sur **Ajouter**.
2. Cliquer sur **Actualiser les listes**. La commande est acceptée avant que la projection H2 soit visible. Si nécessaire, actualiser de nouveau après quelques secondes.
3. Dans **Virements**, sélectionner le bénéficiaire créé. Saisir le RIB débité fictif `234567890123456789012345`, un montant de **150 DH**, la description `Virement de démonstration`, une date et le type **Normal**. Cliquer sur **Créer**, puis actualiser pour voir l’état `PENDING`.
4. Cliquer sur **Exécuter**, puis actualiser. Le virement passe à `EXECUTED`. Depuis `PENDING`, les actions **Rejeter** et **Annuler** sont également possibles. Ces trois états finaux ne permettent aucune autre transition.

Le RIB bénéficiaire est contrôlé par une simulation de format à 24 chiffres. Le montant doit être strictement supérieur à 100 DH et couvert par un solde simulé de 10 000 DH. Utiliser uniquement des données fictives.

## 3. Compiler et tester hors Docker

Pour compiler et tester le code hors Docker, installer Java 17, Maven 3.9 et Node.js 24 :

```powershell
mvn -B verify
Set-Location frontend
npm ci
npm run build
Set-Location ..
```

Le [workflow GitHub Actions](.github/workflows/ci.yaml) exécute ces vérifications et valide la configuration Compose.

## 4. Tester l’assistant après l’ajout de la clé OpenAI

Une fois la clé et le modèle renseignés dans le fichier local `.env`, recréer le conteneur du chatbot depuis la racine du dépôt :

```powershell
docker compose up -d --no-deps --force-recreate chat-bot-service
```

Dans l’interface Angular, demander « Liste des bénéficiaires et des virements ». L’assistant consulte via MCP les données de démonstration déjà enregistrées. Pour vérifier que le chatbot utilise OpenAI, appeler son API :

```powershell
Invoke-RestMethod 'http://localhost:4200/api/chat' -Method Post -ContentType 'application/json' -Body '{"message":"Bonjour, que peux-tu faire ?"}'
```

La réponse doit indiquer `mode: model`.

## 5. Arrêter ou réinitialiser

Pour arrêter la stack en conservant les événements et les projections :

```powershell
docker compose down
```

Pour recommencer avec des listes vides, **la commande `down -v` efface tous les événements Axon et les bases H2 de ce projet** :

```powershell
docker compose down -v
docker compose up --build --wait --wait-timeout 300
```

Si l’interface renvoie `502` ou `503`, vérifier l’état et les journaux des services depuis la racine :

```powershell
docker compose ps
docker compose logs --tail 50 frontend gateway-service
docker compose logs --tail 50 axon-server beneficiary-service transfer-service
```

## 6. Organisation du code

| Dossier | Rôle |
| --- | --- |
| [beneficiary-service](beneficiary-service/) | Commandes Axon, événements, projection H2 des bénéficiaires et API REST/MCP |
| [transfer-service](transfer-service/) | Création et transitions des virements, projection H2 et API REST/MCP |
| [chat-bot-service](chat-bot-service/) | Assistant OpenAI et client MCP en lecture |
| [gateway-service](gateway-service/) | Passerelle Spring Cloud Gateway réactive |
| [discovery-service](discovery-service/) | Registre Eureka |
| [config-service](config-service/) | Configuration centralisée des services |
| [frontend](frontend/) | Interface Angular servie par Nginx |

Le [POM racine](pom.xml) regroupe les six modules Spring. Le flux métier suit **commande → événement stocké dans Axon Server → projection H2 → lecture via REST ou MCP**. La sécurité fait l’objet d’une proposition dans la question 9 du rapport.
