#!/bin/sh
set -eu

# Railway private DNS may become available after this container starts.
# Read the resolver supplied to this container and write an Nginx snippet.
resolver_ip="$(awk '$1 == "nameserver" { print $2; exit }' /etc/resolv.conf)"
if [ -z "$resolver_ip" ]; then
  echo "No DNS nameserver found in /etc/resolv.conf" >&2
  exit 1
fi

case "$resolver_ip" in
  *:*) resolver_ip="[$resolver_ip]" ;;
esac

printf 'resolver %s valid=10s ipv6=on;\n' "$resolver_ip" > /etc/nginx/conf.d/railway-resolver.conf
echo "Configured Nginx DNS resolver: $resolver_ip"
