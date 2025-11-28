#!/usr/bin/env bash
set -euo pipefail

# Helper: copies two local image files into the Postgres container and inserts two menu rows
# Usage: ./scripts/insert_menu_with_images.sh
# This script targets the CORRECT compose DB (restaraunt-pre-template-db-1) that backend uses
# Optionally override container name: DB_CONTAINER=my_db_container ./scripts/insert_menu_with_images.sh

DB_CONTAINER=${DB_CONTAINER:-restaraunt-pre-template-db-1}
IMG1=XXL_height.jpeg
IMG2=AA1C0fCg.jpeg

echo "Using DB container: $DB_CONTAINER"
echo "This is the correct compose DB that the backend uses."

if ! docker inspect $DB_CONTAINER >/dev/null 2>&1; then
  echo "ERROR: container '$DB_CONTAINER' not found. Make sure the DB container is running (docker ps)." >&2
  exit 2
fi

for f in "$IMG1" "$IMG2"; do
  if [ ! -f "$f" ]; then
    echo "ERROR: file '$f' not found in current directory: $(pwd)" >&2
    exit 3
  fi
done

echo "Copying images into container (/tmp)..."
docker cp "$IMG1" "$DB_CONTAINER":/tmp/"$IMG1"
docker cp "$IMG2" "$DB_CONTAINER":/tmp/"$IMG2"

echo "Inserting rows and wiring image bytes in database..."

# Run SQL inside container using psql. We use the same DB credentials as compose (restaurant_user, restaurant_db).
docker exec -i "$DB_CONTAINER" psql -U restaurant_user -d restaurant_db <<'PSQL'
BEGIN;

-- Insert Caesar salad
INSERT INTO menu_items (name, description, price, category, image_url, is_available, cooking_time_minutes, created_at)
VALUES (
  'Салат Цезарь',
  'Классический салат Цезарь с хрустящими крутонами, пармезаном и соусом Цезарь',
  12.50,
  'Салаты',
  NULL,
  true,
  10,
  NOW()
);

-- Attach image bytes from the file we copied into the container
UPDATE menu_items
SET image_data = pg_read_binary_file('/tmp/XXL_height.jpeg')
WHERE name = 'Салат Цезарь' AND image_data IS NULL;

-- Insert Tiramisu
INSERT INTO menu_items (name, description, price, category, image_url, is_available, cooking_time_minutes, created_at)
VALUES (
  'Тирамису',
  'Нежный тирамису со вкусом кофе и маскарпоне',
  6.40,
  'Десерты',
  NULL,
  true,
  0,
  NOW()
);

UPDATE menu_items
SET image_data = pg_read_binary_file('/tmp/AA1C0fCg.jpeg')
WHERE name = 'Тирамису' AND image_data IS NULL;

COMMIT;
PSQL

echo "✓ Done — two rows inserted and images written into image_data."
echo "✓ Verify by running: curl -s http://localhost:8080/api/menu | jq"
echo "✓ Or check DB directly: docker exec -it $DB_CONTAINER psql -U restaurant_user -d restaurant_db -c \"SELECT id,name,octet_length(image_data) FROM menu_items ORDER BY id;\""
