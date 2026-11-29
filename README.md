# TP 3 — Communication asynchrone avec JMS et ActiveMQ

Implémentation d'une communication asynchrone avec Spring Boot,
JMS et un broker externe Apache ActiveMQ Classic.

## 1. Objectifs

- Envoyer et recevoir des messages JMS.
- Mettre en œuvre les modes Queue et Topic.
- Sérialiser et désérialiser des objets Java en JSON.
- Démontrer le principe des Competing Consumers.
- Gérer les erreurs avec les transactions JMS, les relivraisons
  et la Dead Letter Queue (DLQ).

## 2. Technologies

| Technologie | Version |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.3 |
| Apache ActiveMQ Classic | 6.4.0 (version utilisée) |
| Maven Wrapper | 3.3.4 |
| Docker | Infrastructure du broker |
| Jackson | Conversion JSON |

## 3. Architecture

![Architecture JMS](docs/architecture-jms.svg)

Les consommateurs d'une Queue se partagent les messages,
tandis que chaque abonnement actif à un Topic reçoit
une copie du message publié.

## 4. Structure du projet

```text
spring-cloud-tp3/
├── src/main/java/org/example/tp3/
│   ├── config/
│   │   └── JmsConfig.java
│   ├── model/
│   │   └── Commande.java
│   ├── producer/
│   │   └── CommandeProducer.java
│   ├── consumer/
│   │   └── CommandeConsumer.java
│   ├── controller/
│   │   └── CommandeController.java
│   └── Tp3Application.java
├── src/main/resources/
│   └── application.properties
├── screens/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 5. Installation et exécution

### Prérequis

- JDK 17
- Docker
- Git

### Cloner le projet

```powershell
git clone https://github.com/Mouad45-bit/spring-cloud-tp3.git
cd spring-cloud-tp3
```

### Démarrer ActiveMQ

```powershell
docker run -d --name activemq -p 127.0.0.1:61616:61616 -p 127.0.0.1:8161:8161 apache/activemq:latest
```

Si le conteneur existe déjà :

```powershell
docker start activemq
```

Console d'administration : http://localhost:8161/admin/

Identifiants locaux : `admin` / `admin`.

En cas d'erreur HTTP 403, vérifier les adresses IP autorisées
dans le fichier `conf/jetty/jetty-security.xml` du broker.
Docker peut transmettre les connexions depuis sa passerelle réseau.

### Démarrer Spring Boot

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

| Port | Utilisation |
|---|---|
| 8081 | API REST Spring Boot |
| 61616 | Communication JMS / OpenWire |
| 8161 | Console d'administration ActiveMQ |

## 6. API REST

| Méthode | Endpoint | Destination |
|---|---|---|
| POST | `/api/commandes` | Queue `jms.command` |
| POST | `/api/notifications` | Topic `notifications.topic` |

### Envoyer une commande

```powershell
Invoke-RestMethod -Method Post `
    -Uri http://localhost:8081/api/commandes `
    -ContentType "application/json" `
    -Body '{"id":"CMD-001","client":"Alice","montant":99.90}'
```

### Publier une notification

```powershell
Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8081/api/notifications?message=Promo%20du%20jour"
```

Les deux endpoints retournent HTTP `202 Accepted`.
Le client n'attend pas la fin du traitement métier.

## 7. Tests fonctionnels

### 7.1. Queue — Commande valide

Envoi d'une commande valide et réception par un seul consommateur.

[Avant](screens/01-queue-valid/01-before.png) |
[Requête](screens/01-queue-valid/02-request.png) |
[Logs](screens/01-queue-valid/03-logs.png) |
[Après](screens/01-queue-valid/04-after.png)

### 7.2. Competing Consumers

Envoi de plusieurs commandes afin d'observer leur répartition
entre les consommateurs concurrents de la même Queue.

[Avant](screens/02-competing-consumers/01-before.png) |
[Requêtes](screens/02-competing-consumers/02-request.png) |
[Logs](screens/02-competing-consumers/03-logs.png) |
[Après](screens/02-competing-consumers/04-after.png)

### 7.3. Redelivery et transactions JMS

Envoi d'une commande avec un montant négatif.
Le Consumer déclenche une exception, provoquant un rollback
et des relivraisons automatiques.

```powershell
Invoke-RestMethod -Method Post `
    -Uri http://localhost:8081/api/commandes `
    -ContentType "application/json" `
    -Body '{"id":"CMD-ERR","client":"Bob","montant":-5}'
```

Avec la politique par défaut, le message peut subir
une livraison initiale et six relivraisons avant son transfert
vers la DLQ.

Pour reproduire ce test, désactiver temporairement l'annotation
`@JmsListener` de la méthode `recevoirCommande(Message message)`,
afin que la validation métier soit systématiquement exécutée.
Redémarrer l'application avant le test.

[Avant](screens/03-redelivery/01-before.png) |
[Requête](screens/03-redelivery/02-request.png) |
[Logs](screens/03-redelivery/03-logs.png) |
[Tentatives](screens/03-redelivery/04-delivery-count.png) |
[Après](screens/03-redelivery/05-after.png)

### 7.4. Dead Letter Queue

Consultation du message rejeté dans `ActiveMQ.DLQ`,
de son contenu JSON et de ses métadonnées JMS.

[Queues](screens/04-dead-letter-queue/01-queues.png) |
[Messages](screens/04-dead-letter-queue/02-browse.png) |
[Détails](screens/04-dead-letter-queue/03-message-details.png)

Réactiver le deuxième listener Queue après ce test.

### 7.5. Topic — Publish/Subscribe

Publication d'une seule notification, destinée aux deux
abonnés actifs Email et SMS.

[Avant](screens/05-topic-notification/01-before.png) |
[Requête](screens/05-topic-notification/02-request.png) |
[Logs](screens/05-topic-notification/03-logs.png) |
[Après](screens/05-topic-notification/04-after.png)

## 8. Configuration JMS

- Deux beans `JmsTemplate` dédiés aux Queues et Topics.
- Conversion JSON avec `JacksonJsonMessageConverter`.
- Réception asynchrone avec `@JmsListener`.
- Sessions JMS transactionnelles.
- Jusqu'à cinq consommateurs concurrents par listener Queue.
- Un consommateur par listener Topic.

## 9. Conclusion

Ce TP illustre les principaux mécanismes de communication
asynchrone avec JMS, notamment la distribution des messages,
la concurrence, le Publish/Subscribe et la gestion des échecs
de consommation.