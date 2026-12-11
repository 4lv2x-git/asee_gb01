from seed_festivals import FESTIVALS, missing_festivals


def test_missing_festivals_returns_all_defaults_for_empty_database():
    assert missing_festivals([]) == list(enumerate(FESTIVALS))


def test_missing_festivals_preserves_existing_defaults_case_insensitively():
    existing = [{"nombre": FESTIVALS[1]["nombre"].upper()}]

    assert missing_festivals(existing) == [
        (0, FESTIVALS[0]),
        (2, FESTIVALS[2]),
    ]


def test_missing_festivals_returns_nothing_when_all_defaults_exist():
    existing = [{"nombre": festival["nombre"]} for festival in FESTIVALS]

    assert missing_festivals(existing) == []
