#!/bin/sh
# Nakładka dla macOS i Linuksa (także Git Bash i WSL). Cała logika: warsztat.mjs. Windows: warsztat.cmd.
exec node "$(dirname "$0")/warsztat.mjs" "$@"
