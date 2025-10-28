#!/usr/bin/env bash
set -euo pipefail

# gen-keys.sh — Genera llaves JWT (RSA/EC), extrae desde .p12, verifica y copia al proyecto.
# Requisitos: openssl, bash
#
# Uso rápido:
#   ./gen-keys.sh rsa --bits 2048
#   ./gen-keys.sh ec  --curve prime256v1
#   ./gen-keys.sh p12 --file auth-sart-prod.p12 --password "secret" --alias "auth-sart"
#
# Copiar a proyecto:
#   ./gen-keys.sh rsa --bits 2048 --project-path "/ruta/a/auth-server-sart"
#
# Ayuda:
#   ./gen-keys.sh --help

# Valores por defecto
BITS="${BITS:-2048}"
CURVE="${CURVE:-prime256v1}"    # P-256
OUT_PRIV="${OUT_PRIV:-jwt-private.pem}"
OUT_PUB="${OUT_PUB:-jwt-public.pem}"
PROJECT_PATH="${PROJECT_PATH:-}"
P12_FILE="${P12_FILE:-}"
P12_PASS="${P12_PASS:-}"
P12_ALIAS="${P12_ALIAS:-}"

die() { echo "Error: $*" >&2; exit 1; }

need() { command -v "$1" >/dev/null 2>&1 || die "Comando requerido no encontrado: $1"; }

usage() {
  cat <<'EOF'
gen-keys.sh — Genera llaves JWT (RSA/EC), extrae desde .p12, verifica y copia al proyecto.

Modos:
  rsa                    Genera privada PKCS#8 y pública X.509 RSA
    --bits <n>          (opcional) tamaño en bits, default 2048
    --out-priv <file>   (opcional) archivo salida privada, default jwt-private.pem
    --out-pub <file>    (opcional) archivo salida pública, default jwt-public.pem
    --project-path <dir>(opcional) path proyecto para copiar a src/main/resources/keys/

  ec                     Genera privada y pública EC (ES256)
    --curve <name>      (opcional) curva, default prime256v1
    --out-priv <file>   (opcional)
    --out-pub <file>    (opcional)
    --project-path <dir>(opcional)

  p12                    Extrae privada/pública desde PKCS#12
    --file <p12>        (requerido)
    --password <pwd>    (requerido)
    --alias <alias>     (requerido)
    --out-priv <file>   (opcional)
    --out-pub <file>    (opcional)
    --project-path <dir>(opcional)

General:
  --help                 Muestra esta ayuda y sale.

Ejemplos:
  ./gen-keys.sh rsa --bits 3072
  ./gen-keys.sh ec --curve prime256v1
  ./gen-keys.sh p12 --file certs/auth.p12 --password "secret" --alias "auth"
  ./gen-keys.sh rsa --project-path "/home/user/auth-server-sart"
EOF
}

copy_to_project() {
  local priv="$1" pub="$2"
  [[ -z "$PROJECT_PATH" ]] && return 0
  local dest="$PROJECT_PATH/src/main/resources/keys"
  mkdir -p "$dest"
  cp -f "$priv" "$dest/"
  cp -f "$pub"  "$dest/"
  echo "✅ Copiado a: $dest/"
  echo "   - $dest/$(basename "$priv")"
  echo "   - $dest/$(basename "$pub")"
}

verify_pair() {
  local priv="$1" pub="$2"
  echo "🔎 Verificando correspondencia privada/pública..."
  local m1 m2
  m1=$(openssl rsa -in "$priv" -noout -modulus 2>/dev/null | openssl md5 | awk '{print $2}')
  m2=$(openssl rsa -pubin -in "$pub" -noout -modulus 2>/dev/null | openssl md5 | awk '{print $2}')
  if [[ -n "${m1:-}" && -n "${m2:-}" && "$m1" == "$m2" ]]; then
    echo "✅ Verificación OK (modulus coincide)"
  else
    echo "⚠️  No se pudo verificar modulus (EC o formato diferente) — esto es normal para EC."
  fi
}

set_permissions() {
  local priv="$1" pub="$2"
  # Linux/macOS
  if [[ "$(uname -s)" != MINGW* && "$(uname -s)" != CYGWIN* ]]; then
    chmod 600 "$priv" || true
    chmod 644 "$pub"  || true
  fi
}

gen_rsa() {
  echo "🔐 Generando RSA ${BITS} bits..."
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:"$BITS" -out "$OUT_PRIV"
  openssl rsa -in "$OUT_PRIV" -pubout -out "$OUT_PUB"
  set_permissions "$OUT_PRIV" "$OUT_PUB"
  verify_pair "$OUT_PRIV" "$OUT_PUB"
  echo "✅ Listo:"
  echo "   Privada: $OUT_PRIV"
  echo "   Pública: $OUT_PUB"
  copy_to_project "$OUT_PRIV" "$OUT_PUB"
}

gen_ec() {
  echo "🔐 Generando EC ($CURVE)..."
  # Privada EC
  openssl ecparam -name "$CURVE" -genkey -noout -out "$OUT_PRIV"
  # Pública EC
  openssl ec -in "$OUT_PRIV" -pubout -out "$OUT_PUB"
  set_permissions "$OUT_PRIV" "$OUT_PUB"
  echo "✅ Listo:"
  echo "   Privada: $OUT_PRIV"
  echo "   Pública: $OUT_PUB"
  copy_to_project "$OUT_PRIV" "$OUT_PUB"
}

from_p12() {
  [[ -n "$P12_FILE"     ]] || die "--file es requerido en modo p12"
  [[ -n "$P12_PASS"     ]] || die "--password es requerido en modo p12"
  [[ -n "$P12_ALIAS"    ]] || die "--alias es requerido en modo p12"

  echo "📦 Extrayendo desde PKCS#12: $P12_FILE (alias=$P12_ALIAS)"
  local tmp_priv="private_tmp.pem" tmp_cert="cert_tmp.pem"

  # Extrae privada (posible PKCS#1 o con headers y pass)
  openssl pkcs12 -in "$P12_FILE" -passin pass:"$P12_PASS" -nocerts -nodes -out "$tmp_priv"

  # Convierte a PKCS#8 sin pass
  openssl pkcs8 -topk8 -inform PEM -in "$tmp_priv" -outform PEM -nocrypt -out "$OUT_PRIV"

  # Extrae certificado y pública X.509
  openssl pkcs12 -in "$P12_FILE" -passin pass:"$P12_PASS" -clcerts -nokeys -out "$tmp_cert"
  openssl x509 -in "$tmp_cert" -pubkey -noout > "$OUT_PUB"

  rm -f "$tmp_priv" "$tmp_cert"

  set_permissions "$OUT_PRIV" "$OUT_PUB"
  verify_pair "$OUT_PRIV" "$OUT_PUB"
  echo "✅ Listo:"
  echo "   Privada: $OUT_PRIV"
  echo "   Pública: $OUT_PUB"
  copy_to_project "$OUT_PRIV" "$OUT_PUB"
}

# --- Parseo simple de args ---
[[ $# -eq 0 ]] && { usage; exit 1; }
MODE="$1"; shift || true

while [[ $# -gt 0 ]]; do
  case "$1" in
    --help|-h) usage; exit 0 ;;
    --bits)           shift; BITS="${1:-$BITS}" ;;
    --curve)          shift; CURVE="${1:-$CURVE}" ;;
    --out-priv)       shift; OUT_PRIV="${1:-$OUT_PRIV}" ;;
    --out-pub)        shift; OUT_PUB="${1:-$OUT_PUB}" ;;
    --project-path)   shift; PROJECT_PATH="${1:-$PROJECT_PATH}" ;;
    --file)           shift; P12_FILE="${1:-$P12_FILE}" ;;
    --password)       shift; P12_PASS="${1:-$P12_PASS}" ;;
    --alias)          shift; P12_ALIAS="${1:-$P12_ALIAS}" ;;
    *) die "Argumento no reconocido: $1" ;;
  esac
  shift || true
done

need openssl

case "$MODE" in
  rsa) gen_rsa ;;
  ec)  gen_ec ;;
  p12) from_p12 ;;
  *)   die "Modo inválido: $MODE (usa rsa | ec | p12)" ;;
esac
