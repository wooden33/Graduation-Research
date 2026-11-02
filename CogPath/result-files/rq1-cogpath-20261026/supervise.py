"""Persistent RQ1 launch, progress and result collection. No baseline runs."""
import collections
import csv
import json
import os
from pathlib import Path
import subprocess
import sys
import time

CONTROL = Path(__file__).resolve().parent
ROOT = CONTROL.parents[1]
RUNS = ROOT / 'result-files/runs/rq1-cogpath-workflow'
COMMAND = [sys.executable, '-u', 'evaluation/experiment.py', 'run', '--study',
    'evaluation/experiments/studies/rq1_cogpath_workflow.yaml', '--variant', 'cogpath',
    '--model', 'deepseek-v4.1-flash', '--solver-model', 'deepseek-v4.1-flash',
    '--repeat', '3', '--quiet']


def write(path, payload):
    tmp = path.with_suffix(path.suffix + '.tmp')
    tmp.write_text(json.dumps(payload, indent=2) + '\n')
    tmp.replace(path)


def collect(before, final=False):
    run_files = sorted(p for p in RUNS.glob('*/*/rep-*/*/run.json') if str(p) not in before)
    rows = []
    for file in run_files:
        metadata = json.loads(file.read_text())
        repetition = metadata.get('identity', {}).get('repetition', metadata.get('repetition'))
        for state in sorted(file.parent.glob('tasks/*/*/state.json')):
            item = json.loads(state.read_text())
            coverage = item.get('metrics', {}).get('coverage') or {}
            artifacts = Path(item.get('artifacts', '/nonexistent'))
            archived = list(artifacts.glob('*_generated_tests.json'))
            saved = False
            if archived:
                manifest = json.loads(archived[0].read_text())
                saved = (artifacts / manifest['test_file']).is_file()
            ledger = artifacts / 'llm_usage.jsonl'
            usage = [json.loads(line) for line in ledger.read_text().splitlines() if line.strip()] if ledger.is_file() else []
            completed = [u for u in usage if u.get('status') == 'completed']
            rows.append(dict(project=item['project'], **{'class':item['class']},
                repetition=repetition, status=item['status'], line=coverage.get('line'),
                branch=coverage.get('branch'), duration_s=item.get('duration_s'),
                suite_archived=saved, model_calls=len(usage),
                provider_usage_calls=sum(u.get('provider_usage') is not None for u in completed),
                prompt_tokens=sum((u.get('provider_usage') or {}).get('prompt_tokens', 0) or 0 for u in usage),
                completion_tokens=sum((u.get('provider_usage') or {}).get('completion_tokens', 0) or 0 for u in usage),
                run_dir=str(file.parent), artifacts=str(artifacts)))
    if rows:
        tmp = CONTROL / 'class_results.csv.tmp'
        with tmp.open('w', newline='') as handle:
            writer = csv.DictWriter(handle, fieldnames=list(rows[0]))
            writer.writeheader(); writer.writerows(rows)
        tmp.replace(CONTROL / 'class_results.csv')
    counts = dict(collections.Counter(r['status'] for r in rows))
    summary = dict(updated_at=time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime()),
        expected_class_runs=56, status_counts=counts, run_dirs=[str(p.parent) for p in run_files],
        archived_suites=sum(r['suite_archived'] for r in rows), final=final)
    write(CONTROL / 'progress.json', summary)
    return summary


def main():
    adopt = len(sys.argv) == 3 and sys.argv[1] == '--adopt'
    if adopt:
        (CONTROL / 'supervisor.lock').unlink(missing_ok=True)
    fd = os.open(str(CONTROL / 'supervisor.lock'), os.O_CREAT | os.O_EXCL | os.O_WRONLY)
    os.write(fd, str(os.getpid()).encode()); os.close(fd)
    before = set() if adopt else {str(p) for p in RUNS.glob('*/*/rep-*/*/run.json')}
    env = os.environ.copy()
    env['JAVA_HOME'] = '/usr/lib/jvm/java-8-oracle'
    env['PATH'] = env['JAVA_HOME'] + '/bin:' + env['PATH']
    env['NO_PROXY'] = env.get('NO_PROXY', '') + ',127.0.0.1,localhost,172.20.0.1'
    env['no_proxy'] = env['NO_PROXY']
    env['LITELLM_LOCAL_MODEL_COST_MAP'] = 'True'
    with (CONTROL / 'runner.log').open('a') as log:
        if adopt:
            pid = int(sys.argv[2])
            class ExistingProcess:
                returncode = None
                def poll(self):
                    path = Path('/proc') / str(pid) / 'stat'
                    return 0 if not path.exists() or path.read_text().split()[2] == 'Z' else None
            child = ExistingProcess()
            child.pid = pid
        else:
            child = subprocess.Popen(COMMAND, cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT)
        write(CONTROL / 'process.json', dict(supervisor_pid=os.getpid(), runner_pid=child.pid,
            command=COMMAND, cwd=str(ROOT), started_at=time.time(), status='running'))
        while child.poll() is None:
            collect(before)
            time.sleep(30)
        summary = collect(before, final=True)
        codes = []
        with (CONTROL / 'verification.log').open('w') as verification:
            for run in summary['run_dirs']:
                result = subprocess.run([sys.executable, 'evaluation/experiment.py', 'verify',
                    '--run-dir', run], cwd=ROOT, env=env, stdout=verification, stderr=subprocess.STDOUT)
                codes.append(result.returncode)
        complete = (child.returncode in (0, None) and len(codes) == 1 and all(c == 0 for c in codes)
            and summary['status_counts'].get('completed') == 56 and summary['archived_suites'] == 56)
        write(CONTROL / 'finished.json', dict(status='completed' if complete else 'incomplete',
            runner_exit_code=child.returncode, verification_exit_codes=codes, **summary))


if __name__ == '__main__':
    main()
