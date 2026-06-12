#!/bin/sh
(
while true; do
  sleep 10
  if [ -f /etc/letsencrypt/live/${APP_DOMAIN}/fullchain.pem ]; then
    ISSUER=$(openssl x509 -noout -issuer \
      -in /etc/letsencrypt/live/${APP_DOMAIN}/fullchain.pem 2>/dev/null)
    if ! echo "$ISSUER" | grep -qi "localhost"; then
      echo "Real cert detected — reloading nginx"
      nginx -s reload
      sleep 43200
    fi
  fi
done
) &