"""Capture a task boundary in an older serial runner without stopping its child."""
import json
import os
from pathlib import Path
import signal
import time

CONTROL = Path(__file__).resolve().parent
RUNNER = 2193475
RUN = CONTROL.parent / 'runs/rq1-cogpath-workflow/deepseek-v4.1-flash/cogpath/rep-001/20261026T114433268590Z'

def proc(pid):
    path = Path('/proc') / str(pid)
    try:
        return (path / 'stat').read_text().split()[2]
    except FileNotFoundError:
        return None

def children():
    path = Path('/proc') / str(RUNNER) / 'task' / str(RUNNER) / 'children'
    return [int(x) for x in path.read_text().split() if proc(int(x)) not in (None, 'Z')]

def write(value):
    path = CONTROL / 'captured-checkpoint.json'
    tmp = path.with_suffix('.tmp')
    tmp.write_text(json.dumps(value, indent=2) + '\n')
    tmp.replace(path)

while proc(RUNNER) not in (None, 'Z'):
    active = []
    for path in RUN.glob('tasks/*/*/state.json'):
        try:
            state = json.loads(path.read_text())
        except (OSError, ValueError):
            continue
        if state.get('status') == 'running':
            active.append(path)
    if len(active) != 1:
        time.sleep(1)
        continue
    watched = active[0]
    while proc(RUNNER) not in (None, 'Z'):
        state = json.loads(watched.read_text())
        if state.get('status') not in ('completed', 'failed'):
            time.sleep(0.001)
            continue
        os.kill(RUNNER, signal.SIGSTOP)
        captured = False
        try:
            # Wait for the parent to stop before checking for a newly launched child.
            for _ in range(100):
                if proc(RUNNER) == 'T':
                    break
                time.sleep(0.01)
            if proc(RUNNER) == 'T' and not children():
                write({'status': 'captured', 'runner_pid': RUNNER,
                       'run_dir': str(RUN), 'boundary_task': str(watched),
                       'boundary_status': state['status'], 'captured_at': time.time(),
                       'live_children': [], 'next_action': 'resume existing run with project concurrency'})
                captured = True
        finally:
            if not captured and proc(RUNNER) == 'T':
                os.kill(RUNNER, signal.SIGCONT)
        if captured:
            raise SystemExit(0)
        break
    time.sleep(0.1)
write({'status': 'runner_exited_before_capture', 'runner_pid': RUNNER})
