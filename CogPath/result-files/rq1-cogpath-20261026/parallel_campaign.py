"""Take over at an idle task boundary, resume only rep 1 (user requested one run per class)."""
import importlib.util
import json
import os
from pathlib import Path
import signal
import subprocess
import sys
import time

CONTROL = Path(__file__).resolve().parent
ROOT = CONTROL.parents[1]
OLD = 2193475
spec = importlib.util.spec_from_file_location('campaign_monitor', CONTROL / 'supervise.py')
monitor = importlib.util.module_from_spec(spec)
spec.loader.exec_module(monitor)

def state(pid):
    try:
        return (Path('/proc') / str(pid) / 'stat').read_text().split()[2]
    except FileNotFoundError:
        return None

def terminate_helper(pid, expected):
    path = Path('/proc') / str(pid) / 'cmdline'
    if path.exists() and expected.encode() in path.read_bytes():
        os.kill(pid, signal.SIGTERM)

while not (CONTROL / 'captured-checkpoint.json').exists():
    if state(OLD) in (None, 'Z'):
        raise RuntimeError('Original runner exited; inspect before takeover')
    time.sleep(5)
checkpoint = json.loads((CONTROL / 'captured-checkpoint.json').read_text())
if checkpoint.get('status') != 'captured' or state(OLD) != 'T':
    raise RuntimeError('No stopped task boundary available')
children_file = Path('/proc') / str(OLD) / 'task' / str(OLD) / 'children'
if any(state(int(x)) not in (None, 'Z') for x in children_file.read_text().split()):
    os.kill(OLD, signal.SIGCONT)
    raise RuntimeError('Live child detected; original runner restored')
# Preserve the original runtime environment in memory only, never in logs.
env = dict(x.split('=', 1) for x in (Path('/proc') / str(OLD) / 'environ').read_bytes().decode().split('\0') if '=' in x)
terminate_helper(2195745, 'supervise.py')
terminate_helper(2221125, 'report_loop.py')
os.kill(OLD, signal.SIGKILL)
monitor.write(CONTROL / 'process.json', dict(supervisor_pid=os.getpid(), runner_pid=os.getpid(),
    status='running', mode='project_parallel', jobs=4, previous_runner_pid=OLD, started_at=time.time()))
monitor.write(CONTROL / 'parallel-activation.json', dict(status='activated', checkpoint=checkpoint,
    jobs=4, activated_at=time.time(), method_configuration_changed=False))
common = [sys.executable, '-u', 'evaluation/experiment.py', 'run', '--study',
    'evaluation/experiments/studies/rq1_cogpath_workflow.yaml', '--variant', 'cogpath',
    '--model', 'deepseek-v4.1-flash', '--solver-model', 'deepseek-v4.1-flash', '--jobs', '4', '--quiet']
codes = []
with (CONTROL / 'runner.log').open('a') as log:
    for repetition in (1,):
        existing = sorted(monitor.RUNS.glob('deepseek-v4.1-flash/cogpath/rep-{:03d}/*/run.json'.format(repetition)))
        if len(existing) > 1:
            raise RuntimeError('Multiple result directories for one repetition')
        command = common + ['--repeat', '1', '--start-repetition', str(repetition)]
        if existing:
            command += ['--resume', str(existing[0].parent)]
        child = subprocess.Popen(command, cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT)
        monitor.write(CONTROL / 'parallel-child.json', dict(pid=child.pid, repetition=repetition, command=command))
        while child.poll() is None:
            monitor.collect(set())
            subprocess.run([sys.executable, str(CONTROL / 'summarize.py')], cwd=ROOT, env=env,
                stdout=subprocess.DEVNULL, stderr=log)
            time.sleep(30)
        codes.append(child.returncode)
        # Finish and verify the entire repetition before advancing.
        if child.returncode != 0:
            break
        run_files = sorted(monitor.RUNS.glob(
            "deepseek-v4.1-flash/cogpath/rep-{:03d}/*/run.json".format(repetition)))
        if len(run_files) != 1:
            raise RuntimeError("Missing or duplicate repetition directory")
        gate = subprocess.run([sys.executable, "evaluation/experiment.py", "verify",
            "--run-dir", str(run_files[0].parent)], cwd=ROOT, env=env,
            stdout=log, stderr=subprocess.STDOUT)
        if gate.returncode != 0:
            break
summary = monitor.collect(set(), final=True)
verify = []
with (CONTROL / 'verification.log').open('w') as log:
    for run in summary['run_dirs']:
        verify.append(subprocess.run([sys.executable, 'evaluation/experiment.py', 'verify', '--run-dir', run],
            cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT).returncode)
subprocess.run([sys.executable, str(CONTROL / 'summarize.py')], cwd=ROOT, env=env)
complete = (len(codes) == 1 and all(c == 0 for c in codes) and len(verify) == 1 and all(c == 0 for c in verify)
    and summary['status_counts'].get('completed') == 56 and summary['archived_suites'] == 56)
monitor.write(CONTROL / 'finished.json', dict(**summary, status='completed' if complete else 'incomplete',
    runner_exit_codes=codes, verification_exit_codes=verify))
