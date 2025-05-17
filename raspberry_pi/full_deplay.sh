#!/usr/bin/env bash
set -euo pipefail # Exit on error, undefined variable, or pipe failure

# --- Configuration: Adjust these! ---
# SSH URL for your GitLab repository at UIBK
REPO_URL="git@git.uibk.ac.at:informatik/qe/swa_swe/swe/swess25/group2/g2t1.git"

# Base directory where the repository will be cloned into.
# The actual repository will be in $CLONE_PARENT_DIR/$REPO_DIR_NAME
CLONE_PARENT_DIR="$HOME"

# Name of the directory that `git clone` will create (typically the last part of REPO_URL before .git)
REPO_DIR_NAME="g2t1"

# Subdirectory within the cloned repository that contains the RPi application
# (i.e., where your RPi's docker-compose.yml and Dockerfile are)
APP_SUBDIR_IN_REPO="raspberry_pi"

# --- Calculated Paths ---
# Full path to the root of the cloned repository
CLONED_REPO_ROOT_PATH="$CLONE_PARENT_DIR/$REPO_DIR_NAME"
# Full path to the RPi application directory within the cloned repository
APP_ROOT_PATH="$CLONED_REPO_ROOT_PATH/$APP_SUBDIR_IN_REPO"

# Path to the local configuration file (this script expects config.yaml next to it)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" &>/dev/null && pwd)"
HOST_CONFIG_FILE="$SCRIPT_DIR/config.yaml"
# Destination for config.yaml within the RPi application directory
TARGET_CONFIG_FILE_IN_APP="$APP_ROOT_PATH/config.yaml"

# --- Helper Functions ---
log_info() {
    echo "INFO: $1"
}

log_warning() {
    echo "WARNING: $1"
}

log_error() {
    echo "ERROR: $1" >&2
}

# --- Main Script ---

log_info "=== GrooveTrail Raspberry Pi Setup & Deploy Script ==="

# 0. Check for local config.yaml before starting
if [ ! -f "$HOST_CONFIG_FILE" ]; then
    log_error "Source configuration file '$HOST_CONFIG_FILE' not found!"
    log_warning "Please ensure a 'config.yaml' file exists in the same directory as this script."
    exit 1
fi

# 1. Update system packages & install essential tools
log_info "[Step 1/7] Updating system packages & installing essential tools..."
if ! sudo apt-get update -qq; then
    log_error "Failed to update package lists."; exit 1
fi
if ! sudo apt-get install -y -qq --no-install-recommends \
    ca-certificates curl git jq; then # jq added for parsing GitHub API response
    log_error "Failed to install essential tools (ca-certificates, curl, git, jq)."; exit 1
fi
log_info "-> Essential tools installed."

# 2. Install Docker (if not already present)
log_info "[Step 2/7] Installing Docker..."
if ! command -v docker &>/dev/null; then
  log_info "→ Docker not found. Installing via get.docker.com..."
  if curl -fsSL https://get.docker.com | sudo sh; then
    sudo systemctl enable --now docker
    log_info "→ Docker installed and service started/enabled."
    if ! groups "${USER}" | grep -q '\bdocker\b'; then
      sudo usermod -aG docker "${USER}"
      log_info "→ User ${USER} added to the Docker group. This will take effect after the next login."
    fi
  else
    log_error "Docker installation script failed."; exit 1
  fi
else
  log_info "→ Docker is already installed."
fi

# 3. Install Docker Compose plugin (v2) manually if not present
log_info "[Step 3/7] Installing Docker Compose plugin..."
if ! sudo docker compose version &>/dev/null; then
  log_info "→ Docker Compose plugin (v2) not found. Installing manually..."
  
  # Get latest stable version from GitHub API
  LATEST_COMPOSE_VERSION=$(curl -s https://api.github.com/repos/docker/compose/releases/latest | jq -r .tag_name)
  if [ -z "$LATEST_COMPOSE_VERSION" ] || [ "$LATEST_COMPOSE_VERSION" == "null" ]; then
    log_warning "Could not fetch latest Docker Compose version from GitHub API. Using a fallback version."
    LATEST_COMPOSE_VERSION="v2.27.0" # Check GitHub releases for a recent stable version
  fi
  log_info "→ Target Docker Compose version: $LATEST_COMPOSE_VERSION"

  ARCH=$(uname -m)
  TARGET_ARCH=""
  case $ARCH in
    armv7l) TARGET_ARCH="armv7" ;;
    aarch64 | arm64) TARGET_ARCH="aarch64" ;;
    x86_64) TARGET_ARCH="x86_64" ;;
    *) log_error "Unsupported architecture: $ARCH for Docker Compose manual install."; exit 1 ;;
  esac

  DOCKER_CLI_PLUGINS_DIR="/usr/local/lib/docker/cli-plugins" # Common path for user-installed plugins
  sudo mkdir -p "$DOCKER_CLI_PLUGINS_DIR"
  COMPOSE_DOWNLOAD_URL="https://github.com/docker/compose/releases/download/${LATEST_COMPOSE_VERSION}/docker-compose-linux-${TARGET_ARCH}"
  
  log_info "→ Downloading Docker Compose from $COMPOSE_DOWNLOAD_URL to $DOCKER_CLI_PLUGINS_DIR/docker-compose"
  if sudo curl -SL "$COMPOSE_DOWNLOAD_URL" -o "$DOCKER_CLI_PLUGINS_DIR/docker-compose"; then
    sudo chmod +x "$DOCKER_CLI_PLUGINS_DIR/docker-compose"
    if sudo docker compose version &>/dev/null; then
      log_info "→ Docker Compose V2 successfully installed and verified."
    else
      log_error "Docker Compose V2 installation verification failed. Please check manually."; exit 1
    fi
  else
    log_error "Failed to download Docker Compose plugin."; exit 1
  fi
else
  log_info "→ Docker Compose plugin is already installed."
fi

# 4. Install Python, venv, and pip
log_info "[Step 4/7] Installing Python3, python3-venv, python3-pip..."
if ! sudo apt-get install -y -qq python3 python3-venv python3-pip; then
    log_error "Failed to install Python tools."; exit 1
fi
log_info "→ Python tools installed/updated."

# 5. Clone or update repository
log_info "[Step 5/7] Preparing repository at $CLONED_REPO_ROOT_PATH..."
if [ -d "$CLONED_REPO_ROOT_PATH/.git" ]; then
  log_info "→ Repository exists. Attempting 'git pull' in $CLONED_REPO_ROOT_PATH..."
  cd "$CLONED_REPO_ROOT_PATH"
  if git pull --ff-only; then
    log_info "→ 'git pull' (fast-forward) successful."
  else
    log_warning "'git pull --ff-only' failed. Attempting 'git pull' with standard strategy..."
    if git pull; then
        log_info "→ 'git pull' (standard strategy) successful."
    else
        log_error "'git pull' ultimately failed. Please check manually: $CLONED_REPO_ROOT_PATH"; exit 1
    fi
  fi
else
  log_info "→ Repository does not exist. Cloning from $REPO_URL into $CLONE_PARENT_DIR..."
  mkdir -p "$CLONE_PARENT_DIR"
  cd "$CLONE_PARENT_DIR"
  if git clone --depth 1 "$REPO_URL" "$REPO_DIR_NAME"; then # Clones into REPO_DIR_NAME (e.g., g2t1)
    log_info "→ 'git clone' successful. Repository is in $CLONED_REPO_ROOT_PATH."
  else
    log_error "'git clone' failed. Verify REPO_URL and your SSH key setup for git.uibk.ac.at."; exit 1
  fi
fi

# Navigate to the application root within the repository
if [ -d "$APP_ROOT_PATH" ]; then
    log_info "→ Changing directory to application root: $APP_ROOT_PATH"
    cd "$APP_ROOT_PATH"
else
    log_error "Application root directory '$APP_ROOT_PATH' not found after clone/pull."
    log_warning "Expected structure: $CLONED_REPO_ROOT_PATH/$APP_SUBDIR_IN_REPO"
    exit 1
fi

# 6. Copy configuration file
log_info "[Step 6/7] Copying configuration file..."
log_info "→ Copying '$HOST_CONFIG_FILE' to '$TARGET_CONFIG_FILE_IN_APP'..."
if cp "$HOST_CONFIG_FILE" "$TARGET_CONFIG_FILE_IN_APP"; then # TARGET_CONFIG_FILE_IN_APP is now an absolute path
  log_info "→ Configuration file copied."
else
  log_error "Failed to copy configuration file '$HOST_CONFIG_FILE' to '$TARGET_CONFIG_FILE_IN_APP'."; exit 1
fi

# 7. Build Docker images and (re)start containers
log_info "[Step 7/7] Building Docker images and starting containers from $(pwd)..."
# This command will use the docker-compose.yml in the current directory ($APP_ROOT_PATH)
if sudo docker compose up -d --build --remove-orphans; then
  log_info "→ Docker Compose 'up' command successful."
else
  log_error "Failed to execute 'docker compose up'."
  log_info "Displaying last Docker Compose logs:"
  sudo docker compose logs --tail="50" # Shows the last 50 log lines from all services
  exit 1
fi

log_info "============================================================"
log_info "=== Deployment script completed successfully! ==="
log_info "The application should now be running under Docker."
if ! groups "${USER}" | grep -q '\bdocker\b'; then
    log_warning "User ${USER} may have been added to the 'docker' group during this script."
    log_warning "A new login session (e.g., new SSH connection) is required to run Docker commands without 'sudo'."
fi
log_info "Check running containers with: sudo docker ps"
log_info "Check logs with: sudo docker compose -f $APP_ROOT_PATH/docker-compose.yml logs <service_name>" # More explicit
log_info "============================================================"

exit 0