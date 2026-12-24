#!/usr/bin/env python3
"""Load bean purchases and espresso pulls from the coffee sheet into the app's database.

Run the app once first so its database exists, then:

    python3 scripts/import_purchases.py --ios       # running iOS simulator
    python3 scripts/import_purchases.py --android   # running emulator, debug build
    python3 scripts/import_purchases.py --db PATH   # any copy of app.db

Loads the bean rows with Alex's ratings and the flavor notes, and each espresso pull as a
recipe on the bag it came from. Drip brews and Alanna's ratings are not loaded, and neither
are pull dates, target outputs or comments, which Recipes has no columns for.

Existing data is kept, and purchases and pulls that are already in the database are
skipped, so it is safe to run again. A pull edited in the app counts as missing and
would be added again.
"""

import argparse
import csv
import os
import re
import shutil
import sqlite3
import subprocess
import sys
import tempfile
from collections import Counter
from datetime import datetime
from pathlib import Path

APP_ID_IOS = "org.beans.beans"
APP_ID_ANDROID = "org.beans"
DEFAULT_CSV = Path(__file__).resolve().parent.parent / "Coffee  - Sheet1.csv"

# Column positions. The sheet holds several tables side by side with repeated headers.
DATE_ADDED, ROASTED, BRAND, PRODUCT, ROAST, NOTES, _USED_FOR, RATING_ALEX = range(1, 9)
PULL_DATE, PULL_BRAND, PULL_PRODUCT, PULL_GRIND = range(11, 15)
# These two headers are wrong in the sheet: "Wanted Grams out" holds the dose that went in,
# and "Grams In" holds the target output.
PULL_GRAMS_IN, _PULL_TARGET_OUT, PULL_GRAMS_OUT, PULL_TIME, _PULL_NOTES, PULL_TEMPERATURE = range(15, 21)
EXPECTED_HEADERS = {
    DATE_ADDED: "Date Added", ROASTED: "Roasted", BRAND: "Brand", PRODUCT: "Product",
    ROAST: "Roast", NOTES: "Notes", RATING_ALEX: "Rating Alex",
    PULL_DATE: "Date", PULL_BRAND: "Brand", PULL_PRODUCT: "Product",
    PULL_GRIND: "Grinder Setting", PULL_GRAMS_IN: "Wanted Grams out",
    PULL_GRAMS_OUT: "Grams Out", PULL_TIME: "Time",
    PULL_TEMPERATURE: "Temp",
}
UNKNOWN = {"", "n/a", "lost", "?"}


def clean(value):
    value = value.strip()
    return None if value.lower() in UNKNOWN else value


def parse_date(value):
    value = clean(value)
    return datetime.strptime(value, "%m/%d/%Y").date().isoformat() if value else None


def parse_rating(value):
    value = clean(value)
    if value is None:
        return None
    match = re.fullmatch(r"(\d+)/10", value)
    if not match or int(match.group(1)) > 10:
        raise ValueError(f"unexpected rating {value!r}")
    return int(match.group(1))


def parse_roast(value):
    value = clean(value)
    # "blend" describes the beans, not how dark the roast is.
    return None if value is None or value.lower() == "blend" else value


def parse_number(value, unit=""):
    value = clean(value)
    if value is None:
        return None
    match = re.fullmatch(r"(\d+(?:\.\d+)?)\s*" + unit, value)
    if not match:
        raise ValueError(f"unexpected value {value!r}")
    return float(match.group(1))


def read_rows(path):
    """Return the rows below the header, each with its line number in the sheet."""
    with open(path, newline="", encoding="utf-8-sig") as file:
        rows = list(csv.reader(file))
    header = next((i for i, row in enumerate(rows) if "Date Added" in row), None)
    if header is None:
        sys.exit(f"No 'Date Added' header found in {path}")
    for column, name in EXPECTED_HEADERS.items():
        if rows[header][column].strip() != name:
            sys.exit(f"Column {column + 1} should be {name!r}, found {rows[header][column]!r}")

    return list(enumerate(rows[header + 1:], start=header + 2))


def read_purchases(rows):
    purchases = []
    for number, row in rows:
        if not any(cell.strip() for cell in row[DATE_ADDED:RATING_ALEX + 1]):
            continue
        try:
            purchase = {
                "date": parse_date(row[DATE_ADDED]),
                "roasted": parse_date(row[ROASTED]),
                "brand": clean(row[BRAND]),
                "product": clean(row[PRODUCT]),
                "roast": parse_roast(row[ROAST]),
                "notes": [tag.strip() for tag in row[NOTES].split(",") if clean(tag)],
                "rating": parse_rating(row[RATING_ALEX]),
            }
        except ValueError as error:
            sys.exit(f"Row {number}: {error}")
        if not (purchase["date"] and purchase["brand"] and purchase["product"]):
            sys.exit(f"Row {number}: date, brand and product are required")
        purchases.append(purchase)
    # Oldest first, so the newest bag's roast level is the one kept on the bean.
    return sorted(purchases, key=lambda purchase: purchase["date"])


def read_pulls(rows):
    pulls = []
    for number, row in rows:
        if not any(cell.strip() for cell in row[PULL_DATE:PULL_TEMPERATURE + 1]):
            continue
        try:
            seconds = parse_number(row[PULL_TIME], "s")
            pull = {
                "date": parse_date(row[PULL_DATE]),
                "brand": clean(row[PULL_BRAND]),
                "product": clean(row[PULL_PRODUCT]),
                "grind": parse_number(row[PULL_GRIND]),
                "temperature": parse_number(row[PULL_TEMPERATURE], "C"),
                "grams_in": parse_number(row[PULL_GRAMS_IN], "g"),
                "grams_out": parse_number(row[PULL_GRAMS_OUT], "g"),
                "seconds": None if seconds is None else int(seconds),
            }
        except ValueError as error:
            sys.exit(f"Row {number}: {error}")
        if not (pull["date"] and pull["brand"] and pull["product"] and pull["grind"] is not None):
            sys.exit(f"Row {number}: a pull needs a date, brand, product and grinder setting")
        pulls.append(pull)
    # Oldest first: recipes have no date, so their order is the order they were added.
    return sorted(pulls, key=lambda pull: pull["date"])


def find_purchase(db, pull):
    """Return the newest bag bought by the pull's date, or the first one if none was logged yet."""
    bags = db.execute(
        "SELECT purchaseId, purchasedDate FROM Purchases JOIN Beans USING (beanId)"
        " WHERE brand = ? AND product = ? ORDER BY purchasedDate, purchaseId",
        (pull["brand"], pull["product"])).fetchall()
    if not bags:
        sys.exit(f"No purchase found for {pull['brand']} {pull['product']}, pulled {pull['date']}")
    earlier = [bag for bag in bags if bag[1] <= pull["date"]]
    return (earlier[-1] if earlier else bags[0])[0]


def load_pulls(db, pulls):
    # Count identical recipes, because the sheet can hold the same pull twice.
    existing = Counter(db.execute(
        "SELECT purchaseId, grindSize, temperatureC, gramsIn, gramsOut, seconds FROM Recipes"))
    added = 0
    for pull in pulls:
        recipe = (find_purchase(db, pull), pull["grind"], pull["temperature"],
                  pull["grams_in"], pull["grams_out"], pull["seconds"])
        if existing[recipe] > 0:
            existing[recipe] -= 1
            continue
        db.execute(
            "INSERT INTO Recipes (purchaseId, grindSize, temperatureC, gramsIn, gramsOut, seconds)"
            " VALUES (?, ?, ?, ?, ?, ?)", recipe)
        added += 1
    return added


def load(db_path, purchases, pulls):
    db = sqlite3.connect(db_path)
    try:
        db.execute("PRAGMA foreign_keys = ON")
        tables = {name for (name,) in db.execute("SELECT name FROM sqlite_master WHERE type = 'table'")}
        if not {"Beans", "Purchases", "Notes", "Recipes"} <= tables:
            sys.exit("This database has old or missing tables. Reinstall the app, open it once, then try again.")

        added = {"beans": 0, "purchases": 0, "notes": 0}
        skipped = 0
        with db:  # one transaction: everything loads, or nothing does
            for p in purchases:
                key = (p["brand"], p["product"])
                added["beans"] += db.execute(
                    "INSERT OR IGNORE INTO Beans (brand, product) VALUES (?, ?)", key).rowcount
                (bean_id,) = db.execute(
                    "SELECT beanId FROM Beans WHERE brand = ? AND product = ?", key).fetchone()

                if db.execute(
                    "SELECT 1 FROM Purchases WHERE beanId = ? AND purchasedDate = ?",
                    (bean_id, p["date"])).fetchone():
                    skipped += 1
                    continue

                db.execute(
                    "INSERT INTO Purchases (beanId, purchasedDate, roastedDate, rating) VALUES (?, ?, ?, ?)",
                    (bean_id, p["date"], p["roasted"], p["rating"]))
                added["purchases"] += 1
                if p["roast"]:
                    db.execute("UPDATE Beans SET roastLevel = ? WHERE beanId = ?", (p["roast"], bean_id))
                for tag in p["notes"]:
                    added["notes"] += db.execute(
                        "INSERT OR IGNORE INTO Notes (beanId, tag) VALUES (?, ?)", (bean_id, tag)).rowcount
            pulls_added = load_pulls(db, pulls)
        print(f"Added {added['beans']} beans, {added['purchases']} purchases, "
              f"{added['notes']} flavor notes and {pulls_added} pulls. Already there: "
              f"{skipped} purchases and {len(pulls) - pulls_added} pulls.")
    finally:
        db.close()


def run(*command, **kwargs):
    result = subprocess.run(command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, **kwargs)
    if result.returncode != 0:
        sys.exit(f"{' '.join(command)}\n{result.stderr.decode(errors='replace').strip()}")
    return result.stdout


def load_ios(purchases, pulls):
    container = run("xcrun", "simctl", "get_app_container", "booted", APP_ID_IOS, "data").decode().strip()
    db_path = Path(container, "Library/Application Support/databases/app.db")
    if not db_path.exists():
        sys.exit("The app has no database yet. Open it once, then try again.")
    # Fails harmlessly when the app isn't running.
    subprocess.run(["xcrun", "simctl", "terminate", "booted", APP_ID_IOS], stderr=subprocess.DEVNULL)
    load(db_path, purchases, pulls)
    run("xcrun", "simctl", "launch", "booted", APP_ID_IOS)


def load_android(purchases, pulls):
    sdk = os.environ.get("ANDROID_HOME", str(Path.home() / "Library/Android/sdk"))
    adb = shutil.which("adb") or str(Path(sdk, "platform-tools/adb"))

    def app_shell(script, **kwargs):
        return run(adb, "exec-out" if "input" not in kwargs else "shell",
                   f"run-as {APP_ID_ANDROID} sh -c '{script}'", **kwargs)

    run(adb, "shell", "am", "force-stop", APP_ID_ANDROID)
    files = app_shell("ls databases").decode().split()
    if "app.db" not in files:
        sys.exit("The app has no database yet. Open it once, then try again.")

    with tempfile.TemporaryDirectory() as folder:
        local = Path(folder, "app.db")
        for name in ("app.db", "app.db-wal", "app.db-journal"):
            if name in files:
                Path(folder, name).write_bytes(app_shell(f"cat databases/{name}"))
        load(local, purchases, pulls)

        data = local.read_bytes()
        app_shell("cat > databases/app.db.new", input=data)
        if app_shell("cat databases/app.db.new") != data:
            app_shell("rm databases/app.db.new")
            sys.exit("Copying to the emulator failed. Its database was not changed.")
        app_shell("rm -f databases/app.db-wal databases/app.db-shm databases/app.db-journal"
                  " && chmod 660 databases/app.db.new && mv databases/app.db.new databases/app.db")
    run(adb, "shell", "am", "start", "-n", f"{APP_ID_ANDROID}/.MainActivity")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    target = parser.add_mutually_exclusive_group(required=True)
    target.add_argument("--ios", action="store_true", help="load the running iOS simulator")
    target.add_argument("--android", action="store_true", help="load the running Android emulator")
    target.add_argument("--db", type=Path, help="load a database file")
    parser.add_argument("--csv", type=Path, default=DEFAULT_CSV, help="the coffee sheet")
    args = parser.parse_args()

    rows = read_rows(args.csv)
    purchases, pulls = read_purchases(rows), read_pulls(rows)
    if args.ios:
        load_ios(purchases, pulls)
    elif args.android:
        load_android(purchases, pulls)
    elif args.db.exists():
        load(args.db, purchases, pulls)
    else:
        sys.exit(f"{args.db} does not exist")


if __name__ == "__main__":
    main()
