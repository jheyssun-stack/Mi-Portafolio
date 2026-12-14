#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
umask 077
domain="${1:-}"
if ! [[ "$domain" =~ ^[A-Za-z0-9][A-Za-z0-9.-]*\.[a-zA-Z]+$ ]] || ! getent ahostsv4 "$domain" >/dev/null; then
  echo "Usa bash deploy-vps.sh dominio-con-DNS-activo" >&2
  exit 1
fi
if ! sudo docker compose version >/dev/null 2>&1; then
  sudo apt-get update
  sudo apt-get install -y docker.io docker-compose-v2 openssl
  sudo systemctl enable --now docker
fi
if [ ! -f .env ]; then
  sed -e "s/tu-academia.duckdns.org/$domain/g" \
      -e "s/^MYSQL_PASSWORD=.*/MYSQL_PASSWORD=$(openssl rand -hex 32)/" \
      -e "s/^MYSQL_ROOT_PASSWORD=.*/MYSQL_ROOT_PASSWORD=$(openssl rand -hex 32)/" \
      -e "s/^JWT_SECRET=.*/JWT_SECRET=$(openssl rand -hex 48)/" .env.vps.example >.env
fi
chmod 600 .env
grep -Fxq "ACADEMY_DOMAIN=$domain" .env || { echo "El dominio registrado en .env es distinto."; exit 1; }
if grep -Eq '^(MYSQL_PASSWORD|MYSQL_ROOT_PASSWORD|JWT_SECRET)=(REEMPLAZA.*)?$' .env; then exit 1; fi
opts=(-f docker-compose.yml)
if [[ -f backend/app.jar && -f frontend/dist/index.html ]]; then opts+=(-f docker-compose.prebuilt.yml); fi
sudo docker compose "${opts[@]}" --profile vps config -q
sudo docker compose "${opts[@]}" --profile vps up -d --build
for n in {1..35}; do
  if curl -fsS --max-time 6 "https://$domain/api/catalog" | grep -q 'topics'; then
    echo "Academia disponible en https://$domain/"
    exit 0
  fi
  sleep 5
done
sudo docker compose --profile vps ps
echo "Revisa DNS, acceso TCP 80/443 y los registros de Caddy y Spring."
exit 1
