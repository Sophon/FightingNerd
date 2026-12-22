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

## Setup in Project

## Already finished

- [x] created account on Oracle Always Free