"""Check the disposable CI database after each container shutdown."""
import sqlite3
import sys
from pathlib import Path

path = Path(sys.argv[1]).resolve(strict=True)
with sqlite3.connect(path.as_uri() + "?mode=rw", uri=True) as db:
    if db.execute("PRAGMA integrity_check").fetchall() != [("ok",)]:
        raise SystemExit("SQLite integrity check failed")
    migrations = db.execute(
        "SELECT version, checksum, success FROM flyway_schema_history ORDER BY installed_rank"
    ).fetchall()
    if migrations != [("1", -1225515197, 1), ("2", -1875240760, 1), ("3", -2129951762, 1)]:
        raise SystemExit(f"Unexpected migration history {migrations}")
    if sys.argv[2] == "1":
        db.execute(
            """INSERT INTO feed(link, image, title, pub_date, category, site, created_at, updated_at)
               VALUES ('http://localhost/fixture', 'http://localhost/icon', 'Restart test', 1, 'NEWS', 'local', 1, 1)"""
        )
    elif db.execute("SELECT title FROM feed").fetchall() != [("Restart test",)]:
        raise SystemExit("The feed fixture did not survive restart")
