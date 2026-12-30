"""Run the Day 1-12 Spring Boot labs on your machine and screenshot the real results.
Also retakes Days 22, 23 and 31 against the real Day-01 backend.

  pip install playwright && python -m playwright install chromium
  set MYSQL_PASSWORD=yourpassword      (PowerShell: $env:MYSQL_PASSWORD="yourpassword")
  python capture_backend.py            (all)   or   python capture_backend.py 1 4 6
"""
import contextlib, html, json, os, pathlib, re, shutil, signal, socket, subprocess, sys, tempfile, time
import urllib.error, urllib.request
from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent
WIN = os.name == 'nt'
ENV = {**os.environ, 'NG_CLI_ANALYTICS': 'false'}
if os.environ.get('MYSQL_PASSWORD'):
    ENV['SPRING_DATASOURCE_PASSWORD'] = os.environ['MYSQL_PASSWORD']  # no files are edited

def day(n, sub=''):
    return next(ROOT.glob(f'Day-{n:02d}-*')) / sub

def tool(name):
    path = shutil.which(name)
    if not path:
        raise RuntimeError(f'"{name}" was not found on PATH')
    return path

def port_open(port):
    for host in ('127.0.0.1', '::1'):
        with contextlib.suppress(OSError), socket.create_connection((host, port), 1):
            return True
    return False

@contextlib.contextmanager
def server(cwd, port, *cmd):
    if port_open(port):
        raise RuntimeError(f'port {port} is already in use; stop that program first')
    cmd = cmd or ('mvn', '-q', 'spring-boot:run')
    log = tempfile.NamedTemporaryFile('w+', delete=False, suffix='.log')
    proc = subprocess.Popen([tool(cmd[0]), *cmd[1:]], cwd=cwd, env=ENV, stdout=log,
                            stderr=subprocess.STDOUT, start_new_session=not WIN)
    try:
        end = time.time() + 600
        while not port_open(port):
            if proc.poll() is not None or time.time() > end:
                raise RuntimeError(f'{cwd.name} did not start, see {log.name}')
            time.sleep(1)
        yield
    finally:
        if WIN:
            subprocess.run(['taskkill', '/F', '/T', '/PID', str(proc.pid)], capture_output=True)
        else:
            with contextlib.suppress(ProcessLookupError):
                os.killpg(proc.pid, signal.SIGTERM)
        proc.wait()
        for _ in range(60):
            if not port_open(port):
                break
            time.sleep(1)

def call(method, url, body=None, expect=(200,), wait=0):
    """Send a request and return a readable transcript. Fails on an unexpected status."""
    end = time.time() + wait
    while True:
        req = urllib.request.Request(url, method=method, headers={'Content-Type': 'application/json'},
                                     data=json.dumps(body).encode() if body else None)
        try:
            with urllib.request.urlopen(req, timeout=30) as r:
                status, text = r.status, r.read().decode()
        except urllib.error.HTTPError as e:
            status, text = e.code, e.read().decode()
        except OSError as e:
            status, text = 0, str(e)
        if status in expect:
            break
        if time.time() > end:
            raise RuntimeError(f'{method} {url} returned {status}: {text[:300]}')
        time.sleep(3)
    with contextlib.suppress(ValueError):
        text = json.dumps(json.loads(text), indent=2)
    sent = f'\nRequest body: {json.dumps(body)}' if body else ''
    return f'{method} {url}{sent}\nHTTP {status}\n{text}\n'

def path_for(n, name):
    folder = day(n, 'screenshots')
    folder.mkdir(exist_ok=True)
    return folder / f'{name}.png'

def snap_text(b, n, name, *blocks):
    pg = b.new_page(viewport={'width': 1000, 'height': 200})
    pg.set_content('<body style="margin:0;padding:16px;background:#1e1e1e;color:#ddd;font:13px monospace">'
                   f'<pre style="white-space:pre-wrap">{html.escape(chr(10).join(blocks))}</pre></body>')
    pg.screenshot(path=path_for(n, name), full_page=True)
    pg.close()

def snap_url(b, n, name, url, wait_for):
    pg = b.new_page(viewport={'width': 1200, 'height': 800})
    pg.goto(url)
    pg.get_by_text(wait_for).first.wait_for(timeout=90000)
    pg.screenshot(path=path_for(n, name), full_page=True)
    pg.close()

def student(**extra):
    return {'studentName': 'Kiran Nair', 'department': 'CSE',
            'email': f'kiran{int(time.time())}@example.com', 'marks': 87, **extra}

S = 'http://localhost:8080/students'

def d1(b):
    with server(day(1), 8080):
        snap_text(b, 1, 'day01-get-post', call('GET', S), call('POST', S, student(), (201,)))

def d2(b):
    with server(day(2), 8080):
        snap_text(b, 2, 'day02-jpa-crud', call('POST', S, student(), (201,)), call('GET', S + '/marks-above/80'))

def d3(b):
    with server(day(3), 8080):
        snap_text(b, 3, 'day03-paging-jpql', call('GET', S + '/page?sortBy=marks&dir=desc'),
                  call('GET', S + '/top-performers'))

def d4(b):
    with server(day(4), 8080):
        snap_text(b, 4, 'day04-errors', call('GET', S + '/99', expect=(404,)),
                  call('POST', S, {'studentName': '', 'email': 'bad', 'marks': 150}, (400,)))

def d5(b):
    r = subprocess.run([tool('mvn'), '-B', 'test'], cwd=day(5), env=ENV, capture_output=True, text=True,
                       errors='replace')
    if r.returncode:
        raise RuntimeError('tests failed:\n' + r.stdout[-2000:])
    snap_text(b, 5, 'day05-test-results', 'mvn test (output tail)', '\n'.join(r.stdout.splitlines()[-30:]))

def d6(b):
    with server(day(6), 8080):
        snap_url(b, 6, 'day06-swagger-ui', 'http://localhost:8080/swagger-ui.html', 'Student Management REST API')

def d7(b):
    api = 'http://localhost:8080/api'
    with server(day(7), 8080):
        snap_text(b, 7, 'day07-monolith',
                  call('POST', api + '/departments', {'name': 'CSE', 'headOfDepartment': 'Dr. Rao'}),
                  call('POST', api + '/students', {'studentName': 'Kiran', 'departmentName': 'CSE', 'email': 'k@example.com'}),
                  call('POST', api + '/courses', {'courseCode': 'CS101', 'title': 'Java', 'credits': 4}),
                  call('POST', api + '/marks', {'studentId': 1, 'courseId': 1, 'score': 88}))

def d8(b):
    base = day(8)
    with server(base / 'student-service', 8081), server(base / 'course-service', 8082), \
         server(base / 'marks-service', 8083):
        snap_text(b, 8, 'day08-three-services', call('GET', 'http://localhost:8081/api/students'),
                  call('GET', 'http://localhost:8082/api/courses'), call('GET', 'http://localhost:8083/api/marks'))

@contextlib.contextmanager
def cloud():
    base = day(9)
    with server(base / 'eureka-server', 8761), server(base / 'course-service', 8082), \
         server(base / 'marks-service', 8083), server(base / 'student-feign-client', 8081):
        # wait until the client can resolve both services
        call('GET', 'http://localhost:8081/api/students/1/summary', wait=150)
        yield

def d9(b):
    with cloud():
        snap_url(b, 9, 'day09-eureka-dashboard', 'http://localhost:8761', 'MARKS-SERVICE')
        snap_text(b, 9, 'day09-feign-summary', call('GET', 'http://localhost:8081/api/students/1/summary'))

def d10(b):
    with cloud(), server(day(10), 8080):
        snap_text(b, 10, 'day10-gateway-routing', call('GET', 'http://localhost:8080/api/courses', wait=120),
                  call('GET', 'http://localhost:8080/api/students/1/summary', wait=60))

def d11(b):
    url = 'http://localhost:8081/api/students/1/courses'
    with server(day(11), 8081):
        with server(day(8, 'course-service'), 8082):
            live = call('GET', url)
        down = [call('GET', url) for _ in range(3)]
        snap_text(b, 11, 'day11-circuit-breaker', 'course-service running', live, 'course-service stopped',
                  down[-1], call('GET', 'http://localhost:8081/actuator/circuitbreakers'))

def d12(b):
    base = day(12)
    compose = [tool('docker'), 'compose']
    subprocess.run(compose + ['up', '-d'], cwd=base, check=True)
    try:
        time.sleep(20)  # broker start-up
        with server(base / 'student-producer', 8081), server(base / 'marks-consumer', 8083):
            sent = call('POST', 'http://localhost:8081/api/students/register',
                        {'studentId': '101', 'studentName': 'Meera Nair', 'department': 'CSE'})
            end = time.time() + 60
            while True:
                got = call('GET', 'http://localhost:8083/api/marks/events')
                if 'STUDENT_REGISTERED' in got:
                    break
                if time.time() > end:
                    raise RuntimeError('the consumer never received the event')
                time.sleep(3)
            snap_text(b, 12, 'day12-kafka-flow', sent, got)
    finally:
        subprocess.run(compose + ['down'], cwd=base)

def npm_install(folder):
    subprocess.run([tool('npm'), 'install', '--no-audit', '--no-fund'], cwd=folder, check=True)

def retake(n, name, old):
    """Point the day's README at the new real capture and drop the mock-API images."""
    readme = day(n, 'README.md')
    text = readme.read_text(encoding='utf-8')
    text = text.split('\n## Screenshots')[0].rstrip()
    readme.write_text(f'{text}\n\n## Screenshots\n\n![{name}](screenshots/{name}.png)\n', encoding='utf-8')
    for f in day(n, 'screenshots').glob(old):
        f.unlink()

def frontends(b, n):
    port = 4200 if n == 31 else 5173
    cmd = ('npx', 'ng', 'serve', '--port', '4200') if n == 31 else ('npx', 'vite', '--port', '5173', '--strictPort')
    npm_install(day(n))
    name = {22: 'day22-crud', 23: 'day23-list', 31: 'day31-students'}[n]
    with server(day(1), 8080), server(day(n), port, *cmd):
        path = '/students' if n == 31 else ''
        snap_url(b, n, name, f'http://localhost:{port}{path}', 'Aarav Sharma')
    retake(n, name, '*mock-api.png')

def add_to_readme(n):
    readme = day(n, 'README.md')
    text = readme.read_text(encoding='utf-8').split('\n## Screenshots')[0].rstrip() + '\n\n## Screenshots\n'
    for f in sorted(day(n, 'screenshots').glob('*.png')):
        text += f'\n![{f.stem}](screenshots/{f.name})\n'
    readme.write_text(text, encoding='utf-8')

JOBS = {1: d1, 2: d2, 3: d3, 4: d4, 5: d5, 6: d6, 7: d7, 8: d8, 9: d9, 10: d10, 11: d11, 12: d12}
for n in (22, 23, 31):
    JOBS[n] = lambda b, n=n: frontends(b, n)

if __name__ == '__main__':
    wanted = [int(a) for a in sys.argv[1:]] or list(JOBS)
    results = {}
    with sync_playwright() as pw:
        browser = pw.chromium.launch()
        for n in wanted:
            print(f'--- Day {n}', flush=True)
            try:
                JOBS[n](browser)
                if n <= 12:
                    add_to_readme(n)
                results[n] = 'captured'
            except Exception as e:
                results[n] = f'FAILED: {e}'
            print(results[n], flush=True)
        browser.close()
    print('\nSummary')
    for n, r in results.items():
        print(f'  Day {n:>2}: {r.splitlines()[0]}')
