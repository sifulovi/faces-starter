#!/usr/bin/env bash
# Applies changes to the running app as you save. Start the app first: mvn package cargo:run
#   Pages, CSS and scripts are copied at once: refresh the browser.
#   Java, translations, migrations and web.xml redeploy the app: sign in again.
# Options for Maven can be added: ./dev.sh -Ddb.password=...
# Deleted files and changes to pom.xml need a restart of the app.
set -uo pipefail
cd "$(dirname "$0")" || exit 1

app=target/cargo/configurations/glassfish8x/cargo-domain/applications/faces-starter
war=target/faces-starter.war
if [ ! -d "$app" ] || [ ! -f "$war" ]; then
    echo "The app is not running here. Start it first: mvn package cargo:run"
    exit 1
fi

say() { echo "$(date +%T)  $*"; }

# Uses the copy time, not the time of the file, because Faces compares it with when it last read the page.
# web.xml is left out because Maven fills in its values.
copy_pages() {
    rsync -rc --exclude /WEB-INF/web.xml --exclude '*~' --exclude '.*' --out-format='          %n' src/main/webapp/ "$app/"
}

# Code files changed after the given file.
changed_code() {
    find src/main/java src/main/resources src/main/webapp/WEB-INF/web.xml -type f -newer "$1" ! -name '*~' ! -name '.*'
}

redeploy() {
    say "Redeploying..."
    if mvn -q -B package cargo:redeploy "$@" 2>&1 | sed "/^WARNING: /d"; then say "Ready. Sign in again."; else say "Failed, see above. Save again after fixing it."; fi
}

last=$(mktemp) && next=$(mktemp) || exit 1
trap 'rm -f "$last" "$next"' EXIT
trap 'exit 0' INT TERM

touch -r "$war" "$last"    # catches up with changes made since the last build
say "Watching for changes. Ctrl+C stops."
while true; do
    touch "$next"
    if [ -n "$(changed_code "$last")" ]; then
        touch -r "$next" "$last"
        redeploy "$@"
    else
        touch -r "$next" "$last"
    fi
    copied=$(copy_pages) && [ -n "$copied" ] && say "Copied:" && echo "$copied"
    sleep 1
done
