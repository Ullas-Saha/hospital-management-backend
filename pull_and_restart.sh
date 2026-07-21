docker compose down
docker image rm dms-main-service
git pull
docker compose up -d
docker compose logs -f -t