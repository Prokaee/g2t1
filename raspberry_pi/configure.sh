# configure.sh
#!/bin/bash
set -e

GREEN="\033[0;32m"
NC="\033[0m"

source .venv/bin/activate

cd app
python -m main.configuration.init_database
cd ..

cd app
python -m main.configuration.configure_state_file
cd ..

# 5) Haupt-CMD aufrufen (python3 -m main.main)
exec "$@"
