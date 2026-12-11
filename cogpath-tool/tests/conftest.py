from pathlib import Path
import shutil

import pytest


@pytest.fixture
def project(tmp_path):
    def create(kind="maven", junit=4):
        source = Path(__file__).resolve().parents[1] / "examples" / ("{}-junit{}".format(kind, junit))
        destination = tmp_path / ("{} junit{} project".format(kind, junit))
        shutil.copytree(source, destination)
        return destination
    return create
