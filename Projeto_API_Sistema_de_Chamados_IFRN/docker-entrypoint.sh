#!/bin/sh
set -eu

# Em desenvolvimento, gera uma chave efêmera quando JWT_SECRET não foi definida.
# Em produção, sempre forneça JWT_SECRET pelo ambiente ou por um secret manager.
if [ -z "${JWT_SECRET:-}" ]; then
  JWT_SECRET="$(head -c 48 /dev/urandom | base64 | tr -d '\n')"
  export JWT_SECRET
fi

exec "$@"
