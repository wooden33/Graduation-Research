"""Build the ABWS work list from recorded compatibility checks, without models.

Preserve the historical work list. Exclude old tasks that did not pass both
CombinedDriver checks. Add higher-complexity new tasks plus two explicit
controls covering the other verified projects/complexity boundary. Complexity
values have different provenance and are not a common ranking or run budget.
"""
from __future__ import annotations

import csv
import hashlib
import json
from pathlib import Path

EVALUATION = Path(__file__).resolve().parents[1]
ROOT = EVALUATION.parent
DATA = EVALUATION / 'data'
CANDIDATES = Path(__file__).resolve().parent
CONTROLS = {('commons-configuration-2.15.1', 'CombinedConfiguration'),
            ('java-diff-utils-4.17', 'Patch')}


def read_csv(path):
    with path.open(encoding='utf-8-sig', newline='') as handle:
        return list(csv.DictReader(handle))


def checked_audit(path, dataset):
    report = json.loads(path.read_text())
    if report['dataset_sha256'] != hashlib.sha256(dataset.read_bytes()).hexdigest():
        raise ValueError('Audit does not match dataset: {}'.format(dataset))
    rows = read_csv(dataset)
    keys = [(r['project'], r['class']) for r in rows]
    recorded = {(r['project'], r['class']):r for r in report['classes']}
    if len(keys) != len(set(keys)) or set(recorded) != set(keys) or len(recorded) != len(report['classes']):
        raise ValueError('Duplicate or incomplete audit')
    if report['repetitions'] < 2:
        raise ValueError('At least two attempts required')
    for item in recorded.values():
        if item.get('source_sha256'):
            if hashlib.sha256((ROOT / item['source']).read_bytes()).hexdigest() != item['source_sha256']:
                raise ValueError('Source changed since audit: {}'.format(item['source']))
    return rows, recorded


def passed(item):
    attempts = item['attempts']
    return (item['status'] == 'passed' and len(attempts) >= 2
            and all(a['status'] == 'passed' and a.get('path_timeouts') == 0 for a in attempts))


def main():
    original, old_audit = checked_audit(DATA / 'abws_cfg_audit.json', DATA / 'class_list.csv')
    candidates, new_audit = checked_audit(DATA / 'abws_candidate_cfg_audit.json', CANDIDATES / 'pilot.csv')
    verification = json.loads((DATA / 'abws_class_smokes.json').read_text())
    smoke_classes = {(r['project'], r['class']) for r in verification['classes'] if r['status'] == 'verified'
        and r['tests'] == dict(tests=1, failures=0, errors=0, skipped=0)
        and not r['modified_production_files']}
    selected, decisions = [], []
    for rows, audit, historical in ((original, old_audit, True), (candidates, new_audit, False)):
        for row in rows:
            key = row['project'], row['class']
            item = audit[key]
            compatible = passed(item)
            if historical:
                include = compatible
                reason = 'two CFG/path checks passed' if include else 'CFG/path compatibility gate: ' + ', '.join(a['status'] for a in item['attempts'])
                if not item['attempts']:
                    reason = 'CFG/path compatibility gate: ' + item['status']
                action = 'retain' if include else 'exclude'
                metric = 'historical CFG complexity'
            else:
                eligible = int(row['complexity']) > 10 or key in CONTROLS
                include = compatible and key in smoke_classes and eligible
                action = 'add' if include else 'defer'
                reason = ('explicit lower-complexity control' if key in CONTROLS else 'JaCoCo maximum method complexity > 10') if include else 'not selected or compatibility/class-smoke gate not met'
                metric = 'maximum method JaCoCo COMPLEXITY (covered + missed)'
            if include:
                selected.append(row)
            decisions.append(dict(project=row['project'], **{'class':row['class']}, action=action,
                reason=reason, complexity_metric=metric,
                evidence='data/abws_cfg_audit.json' if historical else 'data/abws_candidate_cfg_audit.json; data/abws_class_smokes.json'))
    with (DATA / 'abws_class_list.csv').open('w', encoding='utf-8', newline='') as handle:
        writer = csv.DictWriter(handle, fieldnames=['project','class','complexity'])
        writer.writeheader();writer.writerows(selected)
    with (DATA / 'abws_dataset_changes.csv').open('w', encoding='utf-8', newline='') as handle:
        writer = csv.DictWriter(handle, fieldnames=list(decisions[0]))
        writer.writeheader();writer.writerows(decisions)
    summary = {'scope':'CFG-compatible ABWS dataset; not a repeated end-to-end stability certification',
        'original_classes':len(original), 'classes':len(selected),
        'projects':len({r['project'] for r in selected}),
        'actions':{a:sum(r['action']==a for r in decisions) for a in ('retain','exclude','add','defer')},
        'selection_uses_model_results':False,
        'complexity_warning':'Historical CFG and new JaCoCo complexity are distinct; keep a fixed equal iteration budget across tasks and variants.',
        'dataset_sha256':hashlib.sha256((DATA / 'abws_class_list.csv').read_bytes()).hexdigest()}
    (DATA / 'abws_dataset_summary.json').write_text(json.dumps(summary, indent=2)+'\n')
    print(json.dumps(summary, indent=2))


if __name__ == '__main__':
    main()
