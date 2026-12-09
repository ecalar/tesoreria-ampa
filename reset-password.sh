#!/bin/bash
echo "============================================"
echo " Resetear contrasena de admin a 'admin'"
echo "============================================"
echo
echo "IMPORTANTE: La aplicacion debe estar DETENIDA."
read -p "Pulsa Enter para continuar..."

H2_JAR="$(dirname "$0")/target/dependency/h2-2.2.224.jar"
if [ ! -f "$H2_JAR" ]; then
    echo "No se encuentra el H2 JAR en $H2_JAR"
    exit 1
fi

DB_URL="jdbc:h2:file:./data/ampa_db"

java -cp "$H2_JAR" org.h2.tools.Shell -url "$DB_URL" -user sa -password "" \
  -sql "UPDATE usuario SET password = '\$2a\$10\$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE username = 'admin';"

echo
echo "Contrasena de admin reseteada a 'admin'."