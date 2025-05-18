#!/usr/bin/env bash
set -euo pipefail  # Exit on error, undefined variable, or pipe failure

# --- Configuration: Adjust these! ---
REPO_URL="git@git.uibk.ac.at:informatik/qe/swa_swe/swe/swess25/group2/g2t1.git"
BRANCH="harware/feature/raspberryPI-rest"

# Base directory where the repo will be cloned
CLONE_PARENT_DIR="$HOME"
REPO_DIR_NAME="g2t1"

# Subdirectory within the cloned repo containing the RPi app
APP_SUBDIR_IN_REPO="raspberry_pi"

# Calculated paths
CLONED_REPO_ROOT_PATH="$CLONE_PARENT_DIR/$REPO_DIR_NAME"
APP_ROOT_PATH="$CLONED_REPO_ROOT_PATH/$APP_SUBDIR_IN_REPO"

# Local config.yaml next to this script
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" &>/dev/null && pwd)"
HOST_CONFIG_FILE="$SCRIPT_DIR/config.yaml"
TARGET_CONFIG_FILE_IN_APP="$APP_ROOT_PATH/config.yaml"

# Logging helpers
log_info()    { echo "INFO:    $1"; }
log_warning() { echo "WARNING: $1"; }
log_error()   { echo "ERROR:   $1" >&2; }

log_info "=== GrooveTrail Raspberry Pi Setup & Deploy Script ==="

# 0. Check config.yaml
if [ ! -f "$HOST_CONFIG_FILE" ]; then
  log_error "Source configuration '$HOST_CONFIG_FILE' not found!"
  exit 1
fi

# 1. Update & install essentials
log_info "[1/7] Installing essential tools..."
sudo apt-get update -qq
sudo apt-get install -y -qq --no-install-recommends \
     ca-certificates curl git jq

# 2. Docker
log_info "[2/7] Installing Docker if missing..."
if ! command -v docker &>/dev/null; then
  curl -fsSL https://get.docker.com | sudo sh
  sudo systemctl enable --now docker
  sudo usermod -aG docker "${USER}" || true
else
  log_info "→ Docker already installed."
fi

# 3. Docker Compose v2 plugin
log_info "[3/7] Installing Docker Compose plugin..."
if ! sudo docker compose version &>/dev/null; then
  LATEST_COMPOSE_VERSION=$(curl -s https://api.github.com/repos/docker/compose/releases/latest | jq -r .tag_name || echo "v2.27.0")
  ARCH=$(uname -m)
  case $ARCH in
    armv7l) TARGET_ARCH="armv7" ;;
    aarch64|arm64) TARGET_ARCH="aarch64" ;;
    x86_64) TARGET_ARCH="x86_64" ;;
    *) log_error "Unsupported arch: $ARCH"; exit 1 ;;
  esac
  DOCKER_CLI_PLUGINS_DIR="/usr/local/lib/docker/cli-plugins"
  sudo mkdir -p "$DOCKER_CLI_PLUGINS_DIR"
  sudo curl -SL "https://github.com/docker/compose/releases/download/${LATEST_COMPOSE_VERSION}/docker-compose-linux-${TARGET_ARCH}" \
       -o "$DOCKER_CLI_PLUGINS_DIR/docker-compose"
  sudo chmod +x "$DOCKER_CLI_PLUGINS_DIR/docker-compose"
else
  log_info "→ Docker Compose plugin present."
fi

# 4. Python & venv
log_info "[4/7] Installing Python3, venv, pip..."
sudo apt-get install -y -qq python3 python3-venv python3-pip

# 5. Clone or update repo, checkout branch
log_info "[5/7] Preparing repo at $CLONED_REPO_ROOT_PATH (branch $BRANCH)..."
if [ -d "$CLONED_REPO_ROOT_PATH/.git" ]; then
  cd "$CLONED_REPO_ROOT_PATH"
  git fetch origin "$BRANCH"
  git checkout "$BRANCH"
  git pull --ff-only origin "$BRANCH" || git pull origin "$BRANCH"
else
  cd "$CLONE_PARENT_DIR"
  git clone --branch "$BRANCH" --depth 1 "$REPO_URL" "$REPO_DIR_NAME"
fi

# 6. Copy config.yaml into app folder
log_info "[6/7] Copying config.yaml to app..."
cd "$APP_ROOT_PATH"
cp "$HOST_CONFIG_FILE" "$TARGET_CONFIG_FILE_IN_APP"

# 7. Build & start containers
log_info "[7/7] Building images & starting containers..."
sudo docker compose up -d --build --remove-orphans

log_info "=== Deployment completed! ==="
log_info "Run 'sudo docker ps' to verify containers."
log_info "View logs:  sudo docker compose -f $APP_ROOT_PATH/docker-compose.yml logs -f <service>"
exit 0
