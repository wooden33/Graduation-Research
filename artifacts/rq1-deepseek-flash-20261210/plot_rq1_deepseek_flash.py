"""Read-only RQ1 artifact audit and publication-quality descriptive coverage plots.

Run with a plotting environment; this script never invokes CogPath, Maven, or LLMs.
All generated files are written to --out-dir (the script directory by default).
"""

import argparse
import collections
import csv
import hashlib
import json
import math
import statistics
import subprocess
from html.parser import HTMLParser
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np


class CoverageTable(HTMLParser):
    """Read the first six report-table cells, skipping large diagnostic cells."""

    def __init__(self):
        super().__init__()
        self.rows, self.row, self.cell = [], None, None

    def handle_starttag(self, tag, attrs):
        if tag == "tr":
            self.row = []
        elif tag in ("td", "th") and self.row is not None:
            self.cell = []

    def handle_data(self, text):
        if self.cell is not None and self.row is not None and len(self.row) < 6:
            self.cell.append(text)

    def handle_endtag(self, tag):
        if tag in ("td", "th") and self.cell is not None and self.row is not None:
            self.row.append("".join(self.cell).strip())
            self.cell = None
        elif tag == "tr" and self.row is not None:
            self.rows.append(self.row)
            self.row = None


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def read_csv(path):
    with path.open(encoding="utf-8-sig", newline="") as handle:
        return list(csv.DictReader(handle))


def write_csv(path, rows):
    if rows:
        with path.open("w", encoding="utf-8", newline="") as handle:
            writer = csv.DictWriter(handle, fieldnames=list(rows[0]))
            writer.writeheader()
            writer.writerows(rows)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--workspace", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--out-dir", type=Path, default=Path(__file__).resolve().parent)
    args = parser.parse_args()
    workspace, output = args.workspace.resolve(), args.out_dir.resolve()
    output.mkdir(parents=True, exist_ok=True)
    cogpath = workspace / "CogPath"
    control = cogpath / "result-files/rq1-cogpath-20261026"
    consumed = {}

    def remember(path):
        consumed[str(path.relative_to(workspace))] = sha256(path)
        return path

    def read_json(path):
        return json.loads(remember(path).read_text())

    def relocate(value):
        path = Path(value)
        if path.exists():
            return path
        return cogpath / str(value).split("/CogPath/", 1)[1]

    finished = read_json(control / "finished.json")
    assert len(finished["run_dirs"]) == 1, "Ambiguous campaign; select a run explicitly"
    run = relocate(finished["run_dirs"][0])
    run_meta = read_json(run / "run.json")
    identity = run_meta["identity"]
    assert identity["model"] == "deepseek-v4.1-flash"
    assert identity["study"] == "rq1_cogpath_workflow"
    assert run_meta["status"] == "completed"
    model_identity = read_json(control / "model-identity.json")
    dataset_path = cogpath / "evaluation/data/abws_protocol/test.csv"
    dataset = read_csv(remember(dataset_path))
    assert sha256(dataset_path) == identity["dataset_sha256"]
    expected = {(r["project"], r["class"]) for r in dataset}
    planned = {tuple(task.split("::", 1)) for task in identity["planned_tasks"]}
    assert expected == planned and len(expected) == 56
    assert sha256(run / "class_list.csv") == identity["dataset_sha256"]

    rows, issues = [], []
    audit_counts = collections.Counter()
    project_order = list(dict.fromkeys(r["project"] for r in dataset))
    retry_classes = []
    for state_path in sorted(run.glob("tasks/*/*/state.json")):
        state = read_json(state_path)
        key = (state["project"], state["class"])
        assert key in expected, key
        assert state["status"] == "completed" and state["exit_code"] == 0, key
        artifacts = relocate(state["artifacts"])
        assert artifacts.parent.name == str(state["attempt"]).zfill(3), key
        stem = state["report_file"][:-5]
        summary = read_json(artifacts / (stem + "_run_summary.json"))
        cov = summary["coverage"]
        assert cov == state["metrics"]["coverage"], key
        assert all(math.isfinite(cov[k]) and 0 <= cov[k] <= 100 for k in ("line", "branch"))
        html = CoverageTable()
        html.feed(remember(artifacts / state["report_file"]).read_text())
        final_info = [r for r in html.rows if len(r) >= 6 and r[0] == "INFO"][-1]
        assert math.isclose(float(final_info[4]), cov["line"], abs_tol=1e-6), key
        assert math.isclose(float(final_info[5]), cov["branch"], abs_tol=1e-6), key
        audit_counts["coverage_sources_agree"] += 1
        suite = read_json(artifacts / (stem + "_generated_tests.json"))
        assert sha256(remember(artifacts / suite["test_file"])) == suite["test_sha256"], key
        audit_counts["archived_suite_sha256_matches"] += 1
        source = relocate(suite["project_directory"]) / suite["source_relative_path"]
        assert sha256(remember(source)) == suite["source_sha256"], key
        audit_counts["target_source_sha256_matches"] += 1
        config = read_json(artifacts / "config.resolved.json")
        assert config["model"] == config["solver_model"] == identity["model"], key
        assert config["use_constraints"] and config["use_backward_slice"], key
        assert config["slicing_policy"] == "jev", key
        attempts = sorted((state_path.parent / "attempts").iterdir())
        if len(attempts) > 1:
            retry_classes.append({"project": key[0], "class": key[1],
                                  "attempt_directories": len(attempts),
                                  "selected_attempt": state["attempt"]})
        audit_counts["attempt_directories"] += len(attempts)
        rows.append({"project": key[0], "class": key[1], "repetition": 1,
                     "selected_attempt": state["attempt"], "line_pct": cov["line"],
                     "branch_pct": cov["branch"], "duration_s_selected_attempt": state["duration_s"],
                     "report": str((artifacts / state["report_file"]).relative_to(workspace))})

    assert {(r["project"], r["class"]) for r in rows} == expected and len(rows) == 56
    exported = {(r["project"], r["class"]): r for r in read_csv(remember(control / "rq1_cogpath_class_summary.csv"))}
    for row in rows:
        old = exported[row["project"], row["class"]]
        assert math.isclose(float(old["mean_line"]), row["line_pct"], abs_tol=1e-6)
        assert math.isclose(float(old["mean_branch"]), row["branch_pct"], abs_tol=1e-6)
        assert old["completed_repetitions"] == old["required_repetitions"] == "1"
    project_rows = []
    for project in project_order:
        group = [r for r in rows if r["project"] == project]
        project_rows.append({"project": project, "classes": len(group),
                             "mean_line_pct": statistics.mean(r["line_pct"] for r in group),
                             "mean_branch_pct": statistics.mean(r["branch_pct"] for r in group)})
    old_projects = {r["project"]: r for r in read_csv(remember(control / "rq1_cogpath_project_summary.csv"))}
    for row in project_rows:
        old = old_projects[row["project"]]
        for k in ("line", "branch"):
            assert math.isclose(float(old["mean_" + k]), row["mean_" + k + "_pct"], abs_tol=1e-6)

    summary = {
        "classes": len(rows), "projects": len(project_rows), "runs_per_class": 1,
        "class_macro_line_pct": statistics.mean(r["line_pct"] for r in rows),
        "class_macro_branch_pct": statistics.mean(r["branch_pct"] for r in rows),
        "project_macro_line_pct": statistics.mean(r["mean_line_pct"] for r in project_rows),
        "project_macro_branch_pct": statistics.mean(r["mean_branch_pct"] for r in project_rows),
        "median_class_line_pct": statistics.median(r["line_pct"] for r in rows),
        "median_class_branch_pct": statistics.median(r["branch_pct"] for r in rows),
    }
    old_summary = read_json(control / "result_summary.json")
    for key in ("class_macro_line", "class_macro_branch", "project_macro_line", "project_macro_branch"):
        assert math.isclose(summary[key + "_pct"], old_summary[key], abs_tol=1e-6), key

    original = read_csv(remember(cogpath / "evaluation/data/class_list.csv"))
    original_keys = {(r["project"], r["class"]) for r in original}
    missing_original = [{"project": p, "class": c,
                         "reason": "Not in the 56-class held-out run; no matched-budget result in this campaign"}
                        for p, c in sorted(original_keys - expected)]
    write_csv(output / "original_130_classes_not_in_heldout_run.csv", missing_original)
    write_csv(output / "class_coverage.csv", rows)
    write_csv(output / "project_coverage.csv", project_rows)
    missing = [
        {"item": "Matched comparison methods", "detail": "No complete same-model, same-56-class Panta, HITS or CogPath+OpenHands results found. Historical Qwen/DeepSeek-v3.x results are excluded."},
        {"item": "Independent repetitions", "detail": "One run per class, by recorded user scope override. No repeated-run SD or CI can be estimated. Extra attempt directories are retries, not repetitions."},
        {"item": "Original manuscript RQ1 coverage", "detail": "The 56-class campaign overlaps 48 of the original 130 classes and adds 8 other classes. Matched results for 82 original classes are outside this campaign. The older rq1-main run is a one-class pilot and is not merged."},
        {"item": "Defect detection / mutation results", "detail": "No saved mutation result was found in the selected campaign's task artifact directories. Coverage alone does not establish fault detection."},
        {"item": "Complete end-to-end efficiency comparison", "detail": "Selected-attempt duration and provider usage exist, but no matched baseline costs are available. Full retry accounting and separate adaptive-decision service costs must be checked before a total-cost or speedup claim."},
        {"item": "Fresh final-suite execution", "detail": "This audit checks recorded coverage and archived suite/source hashes. It does not re-execute the saved suites or independently recompute JaCoCo coverage."},
    ]
    write_csv(output / "missing_information.csv", missing)

    colors = {"Line": "#256A9B", "Branch": "#D47934"}
    plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 11,
                         "axes.spines.top": False, "axes.spines.right": False,
                         "axes.spines.left": False, "axes.edgecolor": "#CBD5DF",
                         "text.color": "#192F43", "axes.labelcolor": "#324A5F",
                         "xtick.color": "#4D6172", "ytick.color": "#324A5F",
                         "pdf.fonttype": 42, "svg.fonttype": "none", "savefig.facecolor": "white"})
    fig = plt.figure(figsize=(17, 9.8), facecolor="white")
    fig.text(.055, .949, "CogPath RQ1 | DeepSeek-flash", fontsize=25, weight="bold")
    fig.text(.055, .912, "Native workflow with adaptive BS  |  56 classes / 10 projects  |  one run per class", fontsize=12, color="#586E80")
    cards = [("CLASS MACRO · LINE", summary["class_macro_line_pct"], colors["Line"]),
             ("CLASS MACRO · BRANCH", summary["class_macro_branch_pct"], colors["Branch"]),
             ("PROJECT MACRO · LINE", summary["project_macro_line_pct"], colors["Line"]),
             ("PROJECT MACRO · BRANCH", summary["project_macro_branch_pct"], colors["Branch"])]
    for x, (label, value, color) in zip([.055, .295, .535, .775], cards):
        fig.text(x, .853, label, fontsize=10, color="#687E90", weight="bold")
        fig.text(x, .804, f"{value:.2f}%", fontsize=28, weight="bold", color=color)
    grid = fig.add_gridspec(1, 2, left=.19, right=.96, top=.705, bottom=.178, width_ratios=[1.45, 1], wspace=.25)
    ax = fig.add_subplot(grid[0, 0])
    ordered = sorted(project_rows, key=lambda r: r["mean_branch_pct"], reverse=True)
    labels = {"Collections-28f": "Collections", "Gson-16f": "Gson", "JxPath-22f": "JxPath",
              "Jsoup-93f": "Jsoup", "Compress-47f": "Compress", "Time-13f": "Time",
              "commons-configuration-2.15.1": "commons-configuration", "json-schema-validator-2.0.4": "json-schema-validator",
              "java-diff-utils-4.17": "java-diff-utils", "snakeyaml-2.7": "SnakeYAML"}
    y = np.arange(len(ordered))
    for offset, metric, name in [(-.18, "line", "Line"), (.18, "branch", "Branch")]:
        values = [r["mean_" + metric + "_pct"] for r in ordered]
        ax.barh(y + offset, values, height=.29, color=colors[name], label=name + " coverage", zorder=3)
        for pos, value in zip(y + offset, values):
            ax.text(value + 1, pos, f"{value:.2f}", va="center", fontsize=9, color=colors[name])
    ax.set_yticks(y, [f"{labels[r['project']]}   (n={r['classes']})" for r in ordered], fontsize=10)
    ax.invert_yaxis()
    ax.set_xlim(0, 110)
    ax.set_xticks([0, 20, 40, 60, 80, 100])
    ax.set_xlabel("Final reported coverage (%)", labelpad=9)
    ax.set_title("A  Coverage by project", loc="left", pad=18, fontsize=14, weight="bold")
    ax.grid(axis="x", color="#E5EBF0", linewidth=.8, zorder=0)
    ax.tick_params(axis="y", length=0, pad=9)
    ax.legend(loc="lower right", frameon=False, fontsize=10, bbox_to_anchor=(1, -.19), ncol=2)
    ax = fig.add_subplot(grid[0, 1])
    for key, name in [("line_pct", "Line"), ("branch_pct", "Branch")]:
        values = np.sort([r[key] for r in rows])
        ax.step(np.r_[0, values, 100], np.r_[0, np.arange(1, len(values) + 1) / len(values) * 100, 100],
                where="post", linewidth=2.5, color=colors[name], label=name + " coverage")
    ax.set_xlim(0, 102)
    ax.set_ylim(0, 102)
    ax.set_xticks([0, 20, 40, 60, 80, 100])
    ax.set_yticks([0, 20, 40, 60, 80, 100])
    ax.set_xlabel("Final class coverage (%)", labelpad=9)
    ax.set_ylabel("Classes at or below coverage (%)", labelpad=7)
    ax.set_title("B  Across-class distribution (ECDF)", loc="left", pad=18, fontsize=14, weight="bold")
    ax.grid(color="#E5EBF0", linewidth=.8)
    ax.legend(loc="upper left", frameon=False, fontsize=10)
    fig.text(.055, .083, "Project bars average classes within each project; n is the class count. Class macro weights 56 classes equally; project macro weights 10 projects equally.", fontsize=10, color="#586E80")
    fig.text(.055, .055, "Reported final coverage of selected completed attempts. No matched-method comparison, repeated-run error bars, or fresh suite reruns.", fontsize=10, color="#586E80")
    fig.text(.055, .025, "Source: rq1-cogpath-workflow / rep-001 / 20261026T114433268590Z; model identity snapshot: deepseek-flash (thinking disabled).", fontsize=9, color="#758999")
    for extension in ("png", "pdf", "svg"):
        fig.savefig(output / ("rq1_deepseek_flash_coverage." + extension), dpi=220)
    plt.close(fig)

    # A complete class table makes low-performing cases visible rather than hiding them in means.
    detail = sorted(rows, key=lambda r: (project_order.index(r["project"]), r["branch_pct"], r["class"]))
    matrix = np.array([[r["line_pct"], r["branch_pct"]] for r in detail])
    fig, ax = plt.subplots(figsize=(10.7, 18.5))
    fig.subplots_adjust(left=.57, right=.87, top=.938, bottom=.045)
    image = ax.imshow(matrix, cmap="YlGnBu", vmin=0, vmax=100, aspect="auto")
    ax.set_xticks([0, 1], ["Line (%)", "Branch (%)"], fontsize=11, weight="bold")
    ax.xaxis.tick_top()
    ax.tick_params(axis="both", length=0, pad=8)
    ax.set_yticks(np.arange(len(detail)), [f"{labels[r['project']]} / {r['class']}" for r in detail], fontsize=8.3)
    for i, row in enumerate(matrix):
        for j, value in enumerate(row):
            ax.text(j, i, f"{value:.2f}", ha="center", va="center", fontsize=8.3, color="white" if value >= 68 else "#193043")
    for i in range(1, len(detail)):
        if detail[i]["project"] != detail[i - 1]["project"]:
            ax.axhline(i - .5, color="white", linewidth=3)
    fig.text(.055, .975, "CogPath / DeepSeek-flash: all 56 classes", fontsize=18, weight="bold")
    fig.text(.055, .953, "One run per class; recorded final coverage, sorted within each project by branch coverage.", fontsize=10, color="#586E80")
    cax = fig.add_axes([.90, .60, .018, .25])
    fig.colorbar(image, cax=cax, label="Coverage (%)")
    for extension in ("png", "pdf"):
        fig.savefig(output / ("rq1_deepseek_flash_class_detail." + extension), dpi=190)
    plt.close(fig)

    audit = {"summary": summary, "model_identity": model_identity, "study": identity["study"],
             "run": str(run.relative_to(workspace)), "source_run_status": run_meta["status"],
             "recorded_campaign_status": old_summary["status"], "static_audit_counts": dict(audit_counts),
             "audit_issues": issues, "retry_classes": retry_classes,
             "overlap_with_original_130": len(original_keys & expected),
             "original_classes_outside_this_campaign": len(original_keys - expected),
             "heldout_classes_outside_original_130": len(expected - original_keys),
             "coverage_unit": "Reported final source-class coverage; neither project-instruction-weighted nor pooled-counter coverage",
             "fresh_execution": False, "missing_information": missing,
             "source_sha256": consumed,
             "software": {"matplotlib": matplotlib.__version__, "numpy": np.__version__},
             "git_heads_at_plot_time": {key: subprocess.check_output(["git", "-C", str(folder), "rev-parse", "HEAD"], text=True).strip()
                                        for key, folder in [("archive", workspace), ("cogpath", cogpath)]}}
    (output / "audit.json").write_text(json.dumps(audit, indent=2) + "\n")
    report = ["CogPath RQ1 / DeepSeek-flash — descriptive plots", "", json.dumps(summary, indent=2), "",
              "Audit: 56/56 completed classes; HTML, task state, run summary and exported CSV agree.",
              "Archived suite hashes and corresponding source hashes match for all 56 classes.",
              "No experiment, paid model request, Maven command or suite rerun was executed.", "",
              "Scope: 56 held-out classes, 10 projects, one run per class, adaptive BS (jev).",
              "The original 130-class table is a different dataset/model experiment; do not substitute these means into it.", "",
              "Missing information / limits:"]
    report.extend(f"- {item['item']}: {item['detail']}" for item in missing)
    report += ["", "Reproduce:", "uv run --no-project --python 3.11 --with matplotlib python artifacts/rq1-deepseek-flash-20261210/plot_rq1_deepseek_flash.py"]
    (output / "report.txt").write_text("\n".join(report) + "\n")
    print(json.dumps({"output": str(output), "summary": summary,
                      "audit": dict(audit_counts), "issues": issues}, indent=2))


if __name__ == "__main__":
    main()
