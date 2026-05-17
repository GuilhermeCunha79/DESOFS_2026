# Production Deployment

This directory contains the production deployment assets used by the main GitHub Actions workflow:

- `docker-compose.swarm.yml`: Docker Swarm stack definition for PostgreSQL, Redis, and the DESOFS API.
- `remote-deploy.sh`: Server-side deployment script that renders the stack with Doppler, deploys it to Swarm, validates readiness, and rolls back on failure.

## Target Runtime

- Single DEI cloud server with Docker Engine, Docker Swarm, Docker Compose plugin, Doppler CLI, and `curl` installed.
- Docker Swarm must already be active on the target host.
- Doppler must contain the production values required by `deployment/docker-compose.swarm.yml`.

## Initial Server Preparation

1. Verify required tooling:

   ```bash
   docker --version
   docker compose version
   docker info --format '{{.Swarm.LocalNodeState}}'
   doppler --version
   curl --version
   ```

2. Create the deployment root used by the workflow:

   ```bash
   sudo mkdir -p /opt/desofs-api
   sudo chown "$USER":"$USER" /opt/desofs-api
   ```

3. Confirm the deployment user can run Docker commands.

4. Create a Doppler service token with the minimum required access to the production project/config and store it in the GitHub secret `DOPPLER_TOKEN`.

## Manual Deployment Flow

The CI workflow syncs this directory to the server and then runs:

```bash
STACK_NAME=desofs \
DEPLOY_ROOT=/opt/desofs-api \
APP_IMAGE=docker.io/<dockerhub-username>/desofs-api:<version-tag> \
DOCKERHUB_USERNAME=<dockerhub-username> \
DOCKERHUB_TOKEN=<dockerhub-token> \
HEALTHCHECK_URL=https://<deployment-host>/actuator/health/readiness \
DOPPLER_PROJECT=<doppler-project> \
DOPPLER_CONFIG=<doppler-config> \
DOPPLER_TOKEN=<doppler-service-token> \
bash /opt/desofs-api/deployment/remote-deploy.sh
```

## Why the Deployment Script Renders Then Uses `docker stack deploy`

The production compose file uses Swarm-only `deploy` settings such as:

- `replicas: 2`
- `update_config.parallelism: 1`
- `update_config.order: start-first`
- rollback-aware restart and update policies

Those controls are ignored by plain `docker compose up -d`. For that reason, the deployment script uses Doppler to render the compose file first and then applies the rendered stack with `docker stack deploy`, which is the Docker-supported path for Swarm rolling updates and rollback behavior.

## Required Doppler Variables

At minimum, the production Doppler config must provide values for:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `JWT_SECRET`
- `RATE_LIMIT_REDIS_PASSWORD`
- `TOKEN_REVOCATION_REDIS_PASSWORD`

Optional but supported Doppler-managed overrides include:

- `JWT_EXPIRATION`
- `FILE_MAX_SIZE_BYTES`
- `AUTH_RATE_LIMIT_MAX_PER_IP`
- `AUTH_RATE_LIMIT_WINDOW_SECONDS`
- `REGISTER_RATE_LIMIT_MAX_PER_IP`
- `REGISTER_RATE_LIMIT_WINDOW_SECONDS`
- `AUTH_RATE_LIMIT_MAX_PER_IDENTITY`
- `REGISTER_RATE_LIMIT_MAX_PER_IDENTITY`
- `TOKEN_REVOCATION_REDIS_DATABASE`
- `TOKEN_REVOCATION_REDIS_TIMEOUT`
- `TOKEN_REVOCATION_REDIS_SSL`
- `TOKEN_REVOCATION_REDIS_KEY_PREFIX`
- `RATE_LIMIT_REDIS_TIMEOUT`
- `RATE_LIMIT_REDIS_CONNECT_TIMEOUT`
- `RATE_LIMIT_REDIS_SSL`
- `APP_PUBLISHED_PORT`
- `JAVA_TOOL_OPTIONS` (for example, to set memory limits or GC options)

## Operational Notes

- The API service is constrained to the Swarm manager node because the application currently uses local persistent storage for uploaded documents.
- The stack still runs two API replicas for zero-downtime updates, but both replicas remain on the same host.
- If the deployment validation fails, `remote-deploy.sh` triggers `docker service rollback` for the API service.
