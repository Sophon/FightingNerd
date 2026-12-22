# MIGRATION TO ORACLE

## Phases

1. Setup stuff to host on Oracle's Always Free tier
2. Test deploy ONLY to Oracle
3. Shut down on Fly.io temporarily
    - in case something happens, Fly.io is available for restart
    - deploy code in project stays
4. Shut down Fly.io and remove the leftovers from this project

## Setup on Oracle

- [ ] create VM `SophonVM`
    - config saved as Terraform stack `SophonVM` in Resource Manager, waiting for A1 capacity (all ADs out of capacity)
    - to retry: Resource Manager → Stacks → `SophonVM` → Apply (stack is pinned to AD-3)

- [ ] public IPv4 on the VM
    - couldn't enable during instance creation (subnet created with the instance)
    - if missing: Attached VNICs → VNIC → IPv4 addresses → Edit → Ephemeral public IP

- [ ] observability - Grafana Cloud (free tier), one stack shared by all projects on the VM (2+)
    - every project pushes its own logs to Loki over HTTP, no collector (Alloy, Promtail, ...) on the VM
        - same pattern as at work: app logger → Loki appender → Loki → Grafana
        - each project sets its own `project` label in code, e.g. `project=fightingnerd`
        - each project still logs to stdout, so `docker logs` works when Loki is down
    - Alloy later, only if we want VM metrics (CPU, memory, disk), and then without log collection

- [ ] observability - FightingNerd's Loki env vars on the VM
    - kept in an env file on the VM, never in a repo:
        - `LOKI_ENABLED=true`
        - `LOKI_HOST` - Grafana Cloud Loki URL, without `/loki/api/v1/push`
        - `LOKI_USER` - Loki user id
        - `LOKI_PASSWORD` - Grafana Cloud access token with `logs:write`
    - other projects: same four vars, their own env file

## Setup in Project

- [ ] `docker-compose.yml` in the repo root (we only have `Dockerfile` + `fly.toml` today)
    - takes over what `fly.toml` does: `[env]` vars and the `/data` volume
    - loads the Loki env file from the VM (`env_file`)
- [ ] Grafana dashboard / saved query filtered to `{project="fightingnerd"}`

## Already finished

- [x] observability - bot ships logs to Loki directly (`adapter/outbound/loki`)
    - labels: `project=fightingnerd`, `level`
    - off unless `LOKI_ENABLED=true`; warns at startup if a credential is missing
- [x] created account on Oracle Always Free