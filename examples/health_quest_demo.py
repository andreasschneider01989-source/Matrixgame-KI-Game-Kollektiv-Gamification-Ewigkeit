"""Run a local, consent-first educational health quest demo."""
from datetime import datetime, timezone

from matrixgame_science.health_quest import HealthQuestPlugin


def main() -> None:
    plugin = HealthQuestPlugin()
    print("Default opt-in:", plugin.consent.opted_in)

    plugin.grant_consent(reminders_enabled=False)
    selected = plugin.select_quest(
        "source_literacy",
        now=datetime(2026, 12, 6, 12, 0, tzinfo=timezone.utc),
    )
    print("Selected quest:", selected.quest_id)
    print("Local export:")
    print(plugin.export_json())

    plugin.pause()
    print("Paused; reminders enabled:", plugin.consent.reminders_enabled)
    plugin.delete_all()
    print("Deleted local selections:", plugin.list_selections())


if __name__ == "__main__":
    main()
