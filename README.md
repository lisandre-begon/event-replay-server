# Serveur de Relecture d'Événements

Ce projet est un serveur minimal de relecture d'événements écrit en Scala 3 utilisant l'écosystème ZIO. Il fournit une API HTTP pour créer et interroger des événements et un endpoint WebSocket pour diffuser les événements nouvellement créés aux clients connectés en temps réel. Toutes les données sont stockées en mémoire ; il n'y a pas de base de données externe.

(Je trouvais ça mieux qu'une simple todolist)

## Fonctionnalités

- **POST /events** – Créer un nouvel événement en envoyant un corps JSON `{ "topic": "...", "payload": "..." }`.
- **GET /events** – Lister tous les événements. Le paramètre de requête optionnel `?topic=foo` filtre par sujet.
- **GET /events/{id}** – Récupérer un seul événement par son ID numérique.
- **WebSocket /ws/events** – S'abonner aux événements en direct. Chaque événement est envoyé sous forme de trame de texte JSON. Les messages entrants sont ignorés dans ce MVP.

## Démarrage

### Prérequis

- Java 17 (ou supérieur)
- sbt 1.10.x (ou utilisez simplement le wrapper sbt inclus via `project/build.properties`)

### Exécuter le Serveur

1. Clonez ce dépôt et accédez au répertoire du projet :

   ```bash
   git clone https://github.com/lisandre-begon/event-replay-server.git
   cd event-replay-server
   ```

2. Compilez et exécutez avec sbt :

   ```bash
   sbt run
   ```

   Le serveur démarre sur **localhost:8080**.

### Tester l'API

Utilisez `curl` ou n'importe quel client HTTP pour interagir avec l'API. Par exemple :

```bash
# Créer un événement
curl -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"topic":"test","payload":"hello"}'

# Lister tous les événements
curl http://localhost:8080/events

# Filtrer par sujet
curl http://localhost:8080/events?topic=test

# Obtenir un seul événement par ID
curl http://localhost:8080/events/1
```

### Streaming WebSocket

Pour tester l'endpoint WebSocket, vous pouvez utiliser un outil comme `websocat` :

```bash
websocat ws://localhost:8080/ws/events
```

Chaque fois que vous créez de nouveaux événements via POST, ils seront poussés vers le client WebSocket sous forme de trames JSON.
