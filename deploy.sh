#!/usr/bin/env bash
# One-step deploy of the dasha and transit heat viewer (jyotish-web) from a cloned repository.
#
#   ./deploy.sh                 Docker if available, otherwise build and run with java -jar
#   ./deploy.sh --docker        force Docker
#   ./deploy.sh --java          force java -jar (needs JDK 21, Maven, gcc, git)
#   ./deploy.sh --port 9090     listen on another port (default 8080, or $PORT)
#   ./deploy.sh --skip-tests    java mode: build without running the test suite
#   ./deploy.sh --stop          stop whatever this script started
#   ./deploy.sh --status        show what is running
#
# Saved charts (names with birth details) are kept outside the repository, in ~/.guravenamah/people.tsv, in both
# modes, and survive redeploys. Override the folder with GURAVENAMAH_DATA.
#
# Then open http://<host>:<port>/ (an iPad on the same network can use the machine's IP address).
set -euo pipefail

root="$(cd "$(dirname "$0")" && pwd)"
cd "$root"

mode=auto
port="${PORT:-8080}"
tests=true
action=deploy
image=guravenamah/jyotish-web
container=guravenamah-heat
run_dir="$root/.run"
pid_file="$run_dir/jyotish-web.pid"
log_file="$run_dir/jyotish-web.log"
native="$root/ephemeris-service/build/native"
data_dir="${GURAVENAMAH_DATA:-$HOME/.guravenamah}"

while [ $# -gt 0 ]; do
  case "$1" in
    --docker) mode=docker ;;
    --java) mode=java ;;
    --port) port="$2"; shift ;;
    --skip-tests) tests=false ;;
    --stop) action=stop ;;
    --status) action=status ;;
    -h|--help) sed -n '2,16p' "$0"; exit 0 ;;
    *) echo "Unknown option: $1 (try --help)" >&2; exit 2 ;;
  esac
  shift
done

have() { command -v "$1" >/dev/null 2>&1; }
docker_ok() { have docker && docker info >/dev/null 2>&1; }

stop_all() {
  if docker_ok && docker ps -a --format '{{.Names}}' | grep -qx "$container"; then
    docker rm -f "$container" >/dev/null && echo "Stopped container $container"
  fi
  if [ -f "$pid_file" ] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    kill "$(cat "$pid_file")" && echo "Stopped java process $(cat "$pid_file")"
  fi
  rm -f "$pid_file"
}

wait_healthy() {
  for _ in $(seq 1 60); do
    if curl -fsS --noproxy '*' "http://localhost:$port/health" >/dev/null 2>&1; then
      echo "Heat viewer is up: http://localhost:$port/"
      return 0
    fi
    sleep 1
  done
  echo "The service did not answer on port $port within 60 s." >&2
  return 1
}

if [ "$action" = stop ]; then stop_all; exit 0; fi
if [ "$action" = status ]; then
  if docker_ok; then docker ps --filter "name=^${container}$" --format 'Docker: {{.Names}} {{.Status}} {{.Ports}}'; fi
  if [ -f "$pid_file" ] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then echo "Java: pid $(cat "$pid_file"), log $log_file"; fi
  exit 0
fi

if [ "$mode" = auto ]; then
  if docker_ok; then mode=docker; else mode=java; fi
fi

stop_all
mkdir -p "$data_dir" && chmod 700 "$data_dir"

if [ "$mode" = docker ]; then
  docker_ok || { echo "Docker is not available (install it or use --java)." >&2; exit 1; }
  echo "Building image $image (first build takes a few minutes: Swiss Ephemeris, Maven, tests)..."
  docker build -f jyotish-web/Dockerfile -t "$image" .
  # Runs as your user so the saved-charts file in $data_dir stays yours
  docker run -d --name "$container" --restart unless-stopped -p "$port:8080" \
    --user "$(id -u):$(id -g)" -v "$data_dir:/data" "$image" >/dev/null
  wait_healthy
  echo "Saved charts: $data_dir/people.tsv"
  echo "Logs: docker logs -f $container    Stop: ./deploy.sh --stop"
  exit 0
fi

# java -jar mode
for tool in java javac mvn gcc git curl; do
  have "$tool" || { echo "Missing $tool. Java mode needs JDK 21, Maven, gcc, git and curl (or install Docker)." >&2; exit 1; }
done
jv="$(java -version 2>&1 | sed -n 's/.*version "\([0-9]*\).*/\1/p' | head -1)"
[ "${jv:-0}" -ge 21 ] || { echo "Java 21 or newer is needed (found ${jv:-none})." >&2; exit 1; }

if [ ! -f "$native/libswejni.so" ] && [ ! -f "$native/libswejni.dylib" ]; then
  echo "Building the Swiss Ephemeris library..."
  ephemeris-service/native/build.sh
fi
lib="$native/libswejni.so"; [ -f "$lib" ] || lib="$native/libswejni.dylib"

echo "Building with Maven..."
if [ "$tests" = true ]; then mvn -B -q install; else mvn -B -q install -DskipTests; fi

mkdir -p "$run_dir"
SWE_LIB="$lib" SWE_EPHE_PATH="$native/ephe" PEOPLE_FILE="$data_dir/people.tsv" PORT="$port" \
  nohup java -jar jyotish-web/target/jyotish-web-0.1.0.jar >"$log_file" 2>&1 &
echo $! >"$pid_file"
wait_healthy
echo "Saved charts: $data_dir/people.tsv"
echo "Logs: $log_file    Stop: ./deploy.sh --stop"
