#!/usr/bin/env bash
set -euo pipefail

# Keeps requesting the Always Free A1 VM until Oracle has capacity, cycling through every AD.
# Needs a working OCI CLI config (`oci setup config`).
#
# Usage: scripts/oracleCreateVm.sh <path-to-ssh-public-key>
# Example (caffeinate keeps the Mac awake while it retries):
#   caffeinate -i scripts/oracleCreateVm.sh ~/.ssh/id_ed25519.pub
#
# Optional env overrides:
#   OCI_COMPARTMENT_ID  (default: tenancy from ~/.oci/config)
#   VM_NAME             (default: SophonVM)
#   VCN_NAME            (default: vcn-sophon)
#   VM_OCPUS / VM_MEMORY_GB (default: 1 / 6)
#   OS_NAME / OS_VERSION    (default: Canonical Ubuntu / 24.04)
#   RETRY_SECONDS       (default: 120, pause between full rounds of ADs)

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

if [ $# -ne 1 ]; then
    echo -e "${RED}Usage: $0 <path-to-ssh-public-key>${NC}"
    echo -e "${RED}Example: $0 ~/.ssh/id_ed25519.pub${NC}"
    exit 1
fi

SSH_KEY_FILE="$1"
if [ ! -f "$SSH_KEY_FILE" ]; then
    echo -e "${RED}ERROR: SSH public key not found: $SSH_KEY_FILE${NC}"
    exit 1
fi

VM_NAME="${VM_NAME:-SophonVM}"
VCN_NAME="${VCN_NAME:-vcn-sophon}"
VM_SHAPE="VM.Standard.A1.Flex"
VM_OCPUS="${VM_OCPUS:-1}"
VM_MEMORY_GB="${VM_MEMORY_GB:-6}"
OS_NAME="${OS_NAME:-Canonical Ubuntu}"
OS_VERSION="${OS_VERSION:-24.04}"
RETRY_SECONDS="${RETRY_SECONDS:-120}"

log() {
    echo -e "$(date '+%Y-%m-%d %H:%M:%S') $*"
}

tenancyFromConfig() {
    sed -n 's/^tenancy[[:space:]]*=[[:space:]]*//p' "${OCI_CLI_CONFIG_FILE:-$HOME/.oci/config}" | head -1
}

COMPARTMENT_ID="${OCI_COMPARTMENT_ID:-$(tenancyFromConfig)}"
if [ -z "$COMPARTMENT_ID" ]; then
    echo -e "${RED}ERROR: no compartment - set OCI_COMPARTMENT_ID or run 'oci setup config'${NC}"
    exit 1
fi

log "${CYAN}Looking up resources...${NC}"

# Guards against a duplicate VM, which would also blow the Always Free A1 limit
EXISTING_ID=$(oci compute instance list \
    --compartment-id "$COMPARTMENT_ID" \
    --display-name "$VM_NAME" \
    --query "data[?\"lifecycle-state\" != 'TERMINATED'] | [0].id" \
    --raw-output)
if [ -n "$EXISTING_ID" ] && [ "$EXISTING_ID" != "null" ]; then
    log "${GREEN}$VM_NAME already exists: $EXISTING_ID${NC}"
    exit 0
fi

VCN_ID=$(oci network vcn list \
    --compartment-id "$COMPARTMENT_ID" \
    --display-name "$VCN_NAME" \
    --query "data[0].id" \
    --raw-output)
if [ -z "$VCN_ID" ] || [ "$VCN_ID" == "null" ]; then
    echo -e "${RED}ERROR: VCN '$VCN_NAME' not found${NC}"
    exit 1
fi

SUBNET_ID=$(oci network subnet list \
    --compartment-id "$COMPARTMENT_ID" \
    --vcn-id "$VCN_ID" \
    --query "data[0].id" \
    --raw-output)
if [ -z "$SUBNET_ID" ] || [ "$SUBNET_ID" == "null" ]; then
    echo -e "${RED}ERROR: no subnet in VCN '$VCN_NAME'${NC}"
    exit 1
fi

IMAGE_ID=$(oci compute image list \
    --compartment-id "$COMPARTMENT_ID" \
    --operating-system "$OS_NAME" \
    --operating-system-version "$OS_VERSION" \
    --shape "$VM_SHAPE" \
    --sort-by TIMECREATED \
    --sort-order DESC \
    --query "data[0].id" \
    --raw-output)
if [ -z "$IMAGE_ID" ] || [ "$IMAGE_ID" == "null" ]; then
    echo -e "${RED}ERROR: no '$OS_NAME $OS_VERSION' image for $VM_SHAPE${NC}"
    exit 1
fi

AD_NAMES=()
while IFS= read -r ad; do
    AD_NAMES+=("$ad")
done < <(oci iam availability-domain list \
    --compartment-id "$COMPARTMENT_ID" \
    --query "data[].name" \
    --raw-output | tr -d '[]", ' | sed '/^$/d')
if [ ${#AD_NAMES[@]} -eq 0 ]; then
    echo -e "${RED}ERROR: no availability domains found${NC}"
    exit 1
fi

log "VCN:    $VCN_ID"
log "Subnet: $SUBNET_ID"
log "Image:  $IMAGE_ID ($OS_NAME $OS_VERSION)"
log "ADs:    ${AD_NAMES[*]}"
log "Shape:  $VM_SHAPE, $VM_OCPUS OCPU / $VM_MEMORY_GB GB"
echo ""

launchIn() {
    local ad="$1"
    oci compute instance launch \
        --compartment-id "$COMPARTMENT_ID" \
        --availability-domain "$ad" \
        --display-name "$VM_NAME" \
        --shape "$VM_SHAPE" \
        --shape-config "{\"ocpus\": $VM_OCPUS, \"memoryInGBs\": $VM_MEMORY_GB}" \
        --image-id "$IMAGE_ID" \
        --subnet-id "$SUBNET_ID" \
        --assign-public-ip true \
        --ssh-authorized-keys-file "$SSH_KEY_FILE" \
        --query "data.id" \
        --raw-output 2>&1
}

isRetryable() {
    local output="$1"
    grep -qiE "Out of host capacity|TooManyRequests|InternalError|timed out|Connection" <<< "$output"
}

attempt=0
while true; do
    for ad in "${AD_NAMES[@]}"; do
        attempt=$((attempt + 1))
        log "Attempt #$attempt in $ad..."

        if output=$(launchIn "$ad"); then
            log "${GREEN}Created $VM_NAME in $ad: $output${NC}"
            log "${GREEN}Check its public IP in Compute -> Instances once it's RUNNING${NC}"
            exit 0
        fi

        if isRetryable "$output"; then
            log "${YELLOW}No luck: $(grep -m1 -E '"message":' <<< "$output" || grep -m1 -oiE 'TooManyRequests|InternalError|timed out|Connection.*' <<< "$output")${NC}"
        else
            log "${RED}Non-retryable error, stopping:${NC}"
            echo "$output"
            exit 1
        fi

        # Spacing calls out keeps us clear of OCI's API rate limit
        sleep 10
    done

    log "Round done, next one in ${RETRY_SECONDS}s"
    sleep "$RETRY_SECONDS"
done
