# TaskManager Docker Setup

## Come avviare l'applicazione

### Prerequisiti

- Docker e Docker Compose installati sul sistema

### Avvio rapido

1. **Clona il repository e naviga nella directory principale:**

   ```bash
   cd /Users/antonio/Projects/pricepal
   ```

2. **Avvia tutti i servizi:**

   ```bash
   docker-compose up -d
   ```

3. **Verifica che i servizi siano attivi:**
   ```bash
   docker-compose ps
   ```

### Accesso ai servizi

- **Frontend (Angular)**: http://localhost:4200
- **Backend (Spring Boot)**: http://localhost:8080
- **Database (PostgreSQL)**: localhost:5432
  - Database: `taskmanager`
  - Username: `taskmanager`
  - Password: `taskmanager123`

### Comandi utili

- **Visualizza i log:**
  ```bash
  docker-compose logs -f [service-name]
  ```
- **Ferma tutti i servizi:**

  ```bash
  docker-compose down
  ```

- **Ferma e rimuovi volumi:**

  ```bash
  docker-compose down -v
  ```

- **Ribuilds delle immagini:**

  ```bash
  docker-compose build
  ```

- **Rebuild specifico:**
  ```bash
  docker-compose build [service-name]
  ```

### Struttura del progetto

```
taskmanager/
├── docker-compose.yml          # Orchestrazione dei servizi
├── taskmanagerBE/              # Backend Spring Boot
│   ├── postgres/               # Script di inizializzazione DB
│   │   └── 01-init.sql
│   ├── Dockerfile
│   ├── src/
│   └── pom.xml
└── taskmanagerFE/              # Frontend Angular
    ├── Dockerfile
    ├── nginx.conf
    ├── src/
    └── package.json
```

### Health Checks

I servizi includono health checks automatici:

- PostgreSQL: Verifica connessione database
- Backend: Endpoint `/actuator/health`
- Frontend: Servito tramite Nginx

### Troubleshooting

1. **Porta già in uso:**

   - Modifica le porte nel `docker-compose.yml`

2. **Problemi di build:**

   ```bash
   docker-compose build --no-cache
   ```

3. **Reset completo:**
   ```bash
   docker-compose down -v
   docker system prune -f
   docker-compose up -d
   ```
