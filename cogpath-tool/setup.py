"""Bundle the existing research core; new product code remains under cogpath-tool/.

The sdist carries a private core snapshot so its wheel can be built outside this
archive. No runtime dependency on a sibling checkout or unpublished PyPI package.
"""

from pathlib import Path
import shutil

from setuptools import find_namespace_packages, setup
from setuptools.command.build_py import build_py
from setuptools.command.sdist import sdist

ROOT = Path(__file__).resolve().parent
CORE = ROOT.parent / "CogPath/src"
if not (CORE / "cogpath").is_dir():
    CORE = ROOT / "_core"


class BuildPy(build_py):
    def find_package_modules(self, package, package_dir):
        return [entry for entry in super().find_package_modules(package, package_dir)
                if not (entry[0] == "cogpath" and entry[1] == "version")]


class SourceDistribution(sdist):
    def make_release_tree(self, base_dir, files):
        # setuptools cannot archive ../ paths. Include them under _core instead.
        super().make_release_tree(base_dir, [p for p in files if not p.startswith("../")])
        destination = Path(base_dir) / "_core/cogpath"
        for source in (CORE / "cogpath").rglob("*"):
            relative = source.relative_to(CORE / "cogpath")
            if "__pycache__" in relative.parts or not source.is_file():
                continue
            allowed = source.suffix == ".py" and relative != Path("version.py")
            allowed |= source.suffix == ".toml" and relative.parts[0] == "prompt_templates"
            allowed |= relative in (Path("config.ini"), Path("model_profiles.ini"))
            if allowed:
                target = destination / relative
                target.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(source, target)


setup(
    packages=find_namespace_packages("src", include=["cogpath_cli*"])
        + find_namespace_packages(str(CORE), include=["cogpath*"]),
    package_dir={"": "src", "cogpath": str(CORE / "cogpath")},
    package_data={"cogpath": ["prompt_templates/**/*.toml", "config.ini", "model_profiles.ini"]},
    include_package_data=False,
    cmdclass={"build_py": BuildPy, "sdist": SourceDistribution},
)
