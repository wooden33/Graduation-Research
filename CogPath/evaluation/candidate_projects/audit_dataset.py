"""Read-only, model-free CFG compatibility audit of a class-list CSV.

Run with the CogPath Python environment. Each parse uses an isolated process,
with a timeout, so one unsupported source cannot stop the audit. This does not
measure generated-test quality or establish Maven build stability.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys

EVALUATION = Path(__file__).resolve().parents[1]
ROOT = EVALUATION.parent
sys.path.insert(0, str(EVALUATION))

WORKER = """
import json, sys
from pathlib import Path
from cogpath.cfg.src.comex.codeviews.combined_graph.combined_driver import CombinedDriver
source = Path(sys.argv[1]).read_text(encoding='utf-8')
driver = CombinedDriver(src_language='java', src_code=source)
methods = [m for c in driver.file_obj['class_objects'] for m in c['methods_under_test']]
print('AUDIT_RESULT=' + json.dumps({'nodes':len(driver.graph.nodes), 'edges':len(driver.graph.edges),
    'methods':len(methods), 'empty_path_methods':sum(not m.get('paths') for m in methods)}))
"""


def audit(dataset: Path, repetitions: int, timeout: int) -> dict:
    from experiment import iter_subject_files, read_classes
    from subject_config import source_path

    rows = read_classes(dataset)
    resolved = {}
    for project, item, _ in iter_subject_files(rows):
        key = (project, item['src_name'])
        if key in resolved:
            raise ValueError('Ambiguous subject: {}'.format(key))
        resolved[key] = ROOT / (item['src_path'] if item.get('candidate_id') else source_path(item))
    env = dict(os.environ, PYTHONPATH=str(ROOT / 'src'))
    results = []
    for row in rows:
        path = resolved.get((row['project'], row['class']))
        result = dict(row, source=str(path.relative_to(ROOT)) if path else None, attempts=[])
        if path is None or not path.is_file():
            result['status'] = 'missing_source'
        else:
            result['source_sha256'] = hashlib.sha256(path.read_bytes()).hexdigest()
            for _ in range(repetitions):
                try:
                    run = subprocess.run([sys.executable, '-c', WORKER, str(path)],
                        cwd=str(ROOT), env=env, capture_output=True, text=True, timeout=timeout)
                    markers = [line for line in run.stdout.splitlines() if line.startswith('AUDIT_RESULT=')]
                    attempt = {'returncode':run.returncode}
                    if run.returncode == 0 and markers:
                        attempt.update(json.loads(markers[-1].split('=', 1)[1]))
                        attempt['path_timeouts'] = run.stdout.count('Function timed out after')
                        attempt['status'] = ('path_timeout' if attempt['path_timeouts'] else
                            ('passed' if attempt['nodes'] > 0 and attempt['methods'] > 0 else 'empty_analysis'))
                    else:
                        attempt.update(status='parse_error', error=run.stderr[-2500:])
                except subprocess.TimeoutExpired:
                    attempt = {'status':'timeout', 'timeout_seconds':timeout}
                result['attempts'].append(attempt)
            passed = [a['status'] == 'passed' for a in result['attempts']]
            result['status'] = 'passed' if all(passed) else ('inconsistent' if any(passed) else 'failed')
        results.append(result)
        print('{}/{}: {}'.format(row['project'], row['class'], result['status']), flush=True)
    return {'scope':'Read-only CombinedDriver compatibility including internal path timeouts; no Maven, no model calls',
        'dataset':str(dataset.relative_to(ROOT)),
        'dataset_sha256':hashlib.sha256(dataset.read_bytes()).hexdigest(),
        'repetitions':repetitions, 'timeout_seconds':timeout, 'classes':results}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--dataset', type=Path, default=EVALUATION / 'data/class_list.csv')
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--repetitions', type=int, default=2)
    parser.add_argument('--timeout-seconds', type=int, default=45)
    args = parser.parse_args()
    if args.repetitions < 1 or args.timeout_seconds < 1:
        parser.error('repetitions and timeout must be positive')
    result = audit(args.dataset.resolve(), args.repetitions, args.timeout_seconds)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
