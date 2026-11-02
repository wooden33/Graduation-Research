"""Export observed RQ1 results; missing runs never become zero coverage."""
import collections
import csv
import json
import re
from pathlib import Path
import statistics
import time

CONTROL = Path(__file__).resolve().parent
ROOT = CONTROL.parents[1]


def save_csv(name, rows):
    if not rows:
        return
    path = CONTROL / name
    temp = path.with_suffix('.csv.tmp')
    with temp.open('w', newline='') as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]))
        writer.writeheader(); writer.writerows(rows)
    temp.replace(path)


def main():
    data = list(csv.DictReader((ROOT / 'evaluation/data/abws_protocol/test.csv').open()))
    runs = ROOT / 'result-files/runs/rq1-cogpath-workflow'
    observed = {}
    for path in sorted(runs.glob('*/*/rep-*/*/run.json')):
        metadata = json.loads(path.read_text())
        rep = metadata['identity']['repetition']
        for state in path.parent.glob('tasks/*/*/state.json'):
            item = json.loads(state.read_text())
            observed[(item['project'], item['class'], rep)] = item
    rows = []
    for item in data:
        for rep in range(1):
            state = observed.get((item['project'], item['class'], rep), {})
            coverage = (state.get('metrics') or {}).get('coverage') or {}
            intermediate = {}
            if state.get('status') == 'running' and state.get('config'):
                log = Path(state['config']).parent / 'stderr.log'
                if log.is_file():
                    with log.open('rb') as handle:
                        handle.seek(max(0, log.stat().st_size - 131072))
                        tail = handle.read().decode('utf-8', errors='replace')
                    matches = re.findall(r'Current line Coverage: ([\d.]+)%, branch coverage: ([\d.]+)%', tail)
                    if matches:
                        intermediate = dict(line=float(matches[-1][0]), branch=float(matches[-1][1]))
            rows.append(dict(project=item['project'], **{'class':item['class']}, repetition=rep + 1,
                status=state.get('status', 'not_started'), line=coverage.get('line'),
                branch=coverage.get('branch'), duration_s=state.get('duration_s'),
                intermediate_line=intermediate.get('line'), intermediate_branch=intermediate.get('branch'),
                report=state.get('report_path')))
    save_csv('rq1_cogpath_repetitions.csv', rows)
    classes = []
    for item in data:
        group = [r for r in rows if r['project'] == item['project'] and r['class'] == item['class']]
        complete = [r for r in group if r['status'] == 'completed' and r['line'] is not None and r['branch'] is not None]
        classes.append(dict(project=item['project'], **{'class':item['class']},
            completed_repetitions=len(complete), required_repetitions=1,
            mean_line=statistics.mean(r['line'] for r in complete) if len(complete)==1 else None,
            mean_branch=statistics.mean(r['branch'] for r in complete) if len(complete)==1 else None,
            std_branch=None))
    save_csv('rq1_cogpath_class_summary.csv', classes)
    projects = []
    for project in dict.fromkeys(r['project'] for r in data):
        group = [r for r in classes if r['project'] == project]
        complete = [r for r in group if r['completed_repetitions'] == 1]
        sufficient = len(complete) == len(group)
        projects.append(dict(project=project, classes=len(group), completed_classes=len(complete),
            mean_line=statistics.mean(r['mean_line'] for r in group) if sufficient else None,
            mean_branch=statistics.mean(r['mean_branch'] for r in group) if sufficient else None))
    save_csv('rq1_cogpath_project_summary.csv', projects)
    sufficient = all(r['completed_repetitions']==1 for r in classes)
    summary = dict(method='CogPath (native workflow)', model_alias='deepseek-v4.1-flash',
        updated_at=time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime()),
        status='coverage_complete_pending_artifact_audit' if sufficient else 'incomplete',
        expected_runs=56, expected_classes=56, expected_projects=10,
        status_counts=dict(collections.Counter(r['status'] for r in rows)),
        running_tasks=[{key:r[key] for key in ('project','class','repetition','intermediate_line','intermediate_branch')}
            for r in rows if r['status']=='running'],
        project_macro_line=statistics.mean(r['mean_line'] for r in projects) if sufficient else None,
        project_macro_branch=statistics.mean(r['mean_branch'] for r in projects) if sufficient else None,
        class_macro_line=statistics.mean(r['mean_line'] for r in classes) if sufficient else None,
        class_macro_branch=statistics.mean(r['mean_branch'] for r in classes) if sufficient else None,
        scope='56 held-out classes; no external baseline comparison; single run per class; averages withheld until all 56 classes finish')
    temp = CONTROL / 'result_summary.json.tmp'
    temp.write_text(json.dumps(summary, indent=2)+'\n')
    temp.replace(CONTROL / 'result_summary.json')
    print(json.dumps(summary, indent=2))


if __name__ == '__main__':
    main()
