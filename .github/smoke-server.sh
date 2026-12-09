#!/usr/bin/env bash
# Starts a dedicated server for one loader and checks it reaches "Done" with our content loaded:
# catches what compiling cannot (registration order, block states, recipe and tag JSON).
# Usage: .github/smoke-server.sh <fabric|neoforge>
set -u
loader="$1"
dir="$loader/runs/server"
log="$PWD/smoke-$loader.log"
mkdir -p "$dir"
echo "eula=true" > "$dir/eula.txt"
printf 'online-mode=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\n' > "$dir/server.properties"

# Loom forwards --args to the server; ModDevGradle would take them as the main class.
args=(); [ "$loader" = fabric ] && args=(--args=nogui)
./gradlew ":$loader:runServer" "${args[@]}" > "$log" 2>&1 &
gradle_pid=$!

status=1
for _ in $(seq 1 120); do
	if grep -q 'Done (' "$log"; then status=0; break; fi
	if ! kill -0 "$gradle_pid" 2>/dev/null; then break; fi
	sleep 5
done

pkill -f 'runServer' 2>/dev/null; pkill -f 'net.minecraft.server' 2>/dev/null; kill "$gradle_pid" 2>/dev/null
sleep 3

# Errors that mention our mod (data that failed to parse, missing registrations, crashes).
problems=$(grep -nE 'ERROR|Exception|Couldn.t (parse|load)|Failed to (load|parse)' "$log" | grep -iE 'lyph|backpack' || true)
grep -nE 'LyphBackpack loaded|Done \(' "$log"
if [ -n "$problems" ]; then
	echo "::error::server log mentions problems with our mod"; echo "$problems"; status=1
fi
if [ "$status" -ne 0 ]; then
	echo "::error::$loader server did not start"; tail -n 80 "$log"
fi
exit "$status"
