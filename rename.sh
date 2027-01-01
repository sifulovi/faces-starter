#!/usr/bin/env bash
# Turns this starter into a new project. Run it once, in a fresh clone:
#   ./rename.sh "Order Desk" com.acme.orders ["অর্ডার ডেস্ক"]
# The first value is the name people see, the second the Java package, the third the name in Bangla (optional).
# The project, WAR and database names follow from the first one: order-desk and order_desk.
# At the end it removes itself, the screenshots and the README sections about the starter. The starter's license text is
# kept as LICENSE-starter; choose your own license for the new project.
set -euo pipefail
cd "$(dirname "$0")"

fail() { echo "$*" >&2; exit 1; }

yes=
if [ "${1:-}" = "--yes" ]; then yes=1; shift; fi
[ $# -eq 2 ] || [ $# -eq 3 ] || fail 'Usage: ./rename.sh [--yes] "Order Desk" com.acme.orders ["অর্ডার ডেস্ক"]'

export NAME=$1 PACKAGE=$2 NAME_BN=${3:-$1}
[[ $NAME =~ ^[A-Za-z][A-Za-z0-9\ -]*$ ]] || fail "The name must start with a letter and use only English letters, digits, spaces and hyphens."
[[ $PACKAGE =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]] || fail "The package must look like com.acme.orders, in small letters."
[[ $NAME_BN != *[\<\>\&\\]* ]] || fail 'The Bangla name cannot contain < > & or \.'
for part in ${PACKAGE//./ }; do
    case $part in
        abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|false|final|finally|float|for|goto|if|implements|import|instanceof|int|interface|long|native|new|null|package|private|protected|public|return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|true|try|void|volatile|while|_)
            fail "\"$part\" is a Java keyword and cannot be part of the package." ;;
    esac
done

SLUG=$(echo "$NAME" | tr '[:upper:]' '[:lower:]' | tr -s ' -' '-' | sed 's/-$//')
DB=${SLUG//-/_}
ENV_PREFIX=$(echo "$DB" | tr '[:lower:]' '[:upper:]')
GROUP=${PACKAGE%.*}
PACKAGE_PATH=${PACKAGE//./\/}
export SLUG DB ENV_PREFIX GROUP PACKAGE_PATH
[ ${#DB} -le 63 ] || fail "The name is too long for a PostgreSQL database."
case $DB in postgres|template0|template1|public|pg_*) fail "PostgreSQL reserves the name $DB." ;; esac

[ -d src/main/java/com/sio/starter ] || fail "This project was already renamed."
command -v perl > /dev/null || fail "This script needs perl."
if git rev-parse --is-inside-work-tree > /dev/null 2>&1 && [ -n "$(git status --porcelain)" ]; then
    fail "Commit or undo your changes first, so you can go back if needed."
fi

cat <<SUMMARY
Folder      $PWD
Name        $NAME
Bangla      $NAME_BN
Package     $PACKAGE
Project     $SLUG
Database    $DB
SUMMARY
if [ -z "$yes" ]; then
    read -r -p "Rename the project in this folder? [y/N] " answer
    [[ $answer == [yY]* ]] || fail "Nothing was changed."
fi

# All names are replaced in one pass, so a new name that contains an old one is safe.
find . \( -name .git -o -name target -o -name node_modules \) -prune -o -type f ! -name rename.sh ! -name '*.woff2' ! -name '*.png' ! -name LICENSE -print0 |
    xargs -0 perl -pi -e '
        BEGIN {
            %new = (
                "com.sio.starter" => $ENV{PACKAGE},
                "com/sio/starter" => $ENV{PACKAGE_PATH},
                "<groupId>com.sio</groupId>" => "<groupId>$ENV{GROUP}</groupId>",
                "Faces Starter" => $ENV{NAME},
                "ফেসেস স্টার্টার" => $ENV{NAME_BN},
                "faces-starter" => $ENV{SLUG},
                "faces_starter" => $ENV{DB},
                "jdbc/starter" => "jdbc/$ENV{SLUG}",
                "datasource.datasource.starter" => "datasource.datasource.$ENV{SLUG}",
                "persistence-unit name=\"starter\"" => "persistence-unit name=\"$ENV{SLUG}\"",
                "starter.sampleData" => "$ENV{SLUG}.sampleData",
                "starter.lang" => "$ENV{SLUG}.lang",
                "starter.sidebar" => "$ENV{SLUG}.sidebar",
                "STARTER_ADMIN_PASSWORD" => "$ENV{ENV_PREFIX}_ADMIN_PASSWORD",
            );
            $old = join "|", map { quotemeta } sort { length $b <=> length $a } keys %new;
        }
        s/($old)/$new{$1}/g;'

# Through a temporary folder, because the new package can be inside the old one.
for root in src/main/java src/main/resources; do
    mv "$root/com/sio/starter" "$root/.renaming"
    rmdir "$root/com/sio" "$root/com" 2> /dev/null || true
    mkdir -p "$root/$(dirname "$PACKAGE_PATH")"
    mv "$root/.renaming" "$root/$PACKAGE_PATH"
done

perl -0pi -e 's/## Screenshots\n.*?(?=^## Run it)//ms; s/^This is a preview:.*?\n\n//ms; s/\n## License\n.*//s' README.md
rm -rf docs/dashboard.png docs/employees-dark.png docs/phone-bangla.png
rmdir docs 2> /dev/null || true
# The starter's license text has to stay, but it is not the license of the new project.
mv LICENSE LICENSE-starter
rm -- rename.sh

cat <<DONE

Done. Next:
  1. Check the changes:       git status
  2. Create the database:     sudo -u postgres psql < setup-database.sql
  3. Start the app:           ${ENV_PREFIX}_ADMIN_PASSWORD='pick-something' mvn clean package cargo:run
  4. Replace the logo:        src/main/webapp/resources/app/logo.svg
  5. Use your own repository: git remote set-url origin <address of the new repository>
DONE
