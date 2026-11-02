"""Refresh CSV/JSON outputs while the existing RQ1 runner is alive."""
import json
from pathlib import Path
import subprocess
import sys
import time

control = Path(__file__).resolve().parent
pid = json.loads((control / 'process.json').read_text())['runner_pid']
while True:
    try:
        result = subprocess.run([sys.executable, str(control / 'summarize.py')],
            cwd=control.parents[1], capture_output=True, text=True)
        print(time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime()), 'refresh_exit_code', result.returncode, flush=True)
        if result.returncode:
            print(result.stderr[-1500:], flush=True)
    except OSError as exc:
        print(type(exc).__name__, flush=True)
    stat = Path('/proc') / str(pid) / 'stat'
    if not stat.exists() or stat.read_text().split()[2] == 'Z':
        break
    time.sleep(30)
