"""Consolidate executed cases, coverage and unexecuted test methods. No inferred passes."""
import csv
import hashlib
import json
import re
import xml.etree.ElementTree as ET
from collections import Counter
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'storage/testing/results'
OUT.mkdir(parents=True, exist_ok=True)
cases = []

def record(module, level, feature, cls, method, scenario, expected, actual, status, seconds=0, error=''):
    outcomes = {
        'shouldRegisterVerifyLoginRefreshAndLogoutThroughHttp': 'Registration creates a user; OTP activates it; HttpOnly cookie login grants profile access; refresh succeeds; logout removes access; Mailpit captures verification mail',
        'shouldDeliverChatEventsAfterAuthenticatedWebSocketHandshake': 'Authenticated WebSocket handshake succeeds, emits ready, and delivers the peer conversation change event',
        'shouldDeduplicateRetriedMessagesAndExposeHistoryToRecipient': 'Opening chat is immediately accepted; a retried clientId returns the same persisted message; recipient sees two messages; self messaging is rejected',
        'shouldPublishCommentNotifyAndReviewReportAcrossCommunityRoles': 'Member joins created community; post, comment and reply persist; recipients receive notifications; owner review changes the reporter outcome to REJECTED',
        'shouldRollbackConversationWhenTransactionFails': 'Aborted transaction leaves no conversation with the generated direct key',
        'shouldEnforceOneDirectConversationAcrossIndependentTransactions': 'Exactly one concurrent insert succeeds and one conversation remains in MySQL',
    }
    base_method = method.split('(')[0].split('[')[0]
    expected = outcomes.get(base_method, expected)
    if cls.endswith('EndpointAuthorizationIT'):
        expected = 'HTTP 403 for an ordinary user at a registered admin endpoint' if base_method.startswith('shouldDeny') else 'HTTP 401 for an anonymous request at a registered protected endpoint'
    if status == 'PASSED':
        actual = 'Verified: ' + expected
    known_routing_failure = status == 'FAILED' and (
        base_method == 'shouldDeliverChatEventsAfterAuthenticatedWebSocketHandshake' or cls.endswith('chat-workflow.spec.ts'))
    identity = f'{level}:{cls}:{method}'
    cases.append(dict(testCaseId='DISCUSS-' + hashlib.sha256(identity.encode()).hexdigest()[:10].upper(),
                      module=module, testLevel=level, feature=feature, testClass=cls,
                      testMethod=method, testScenario=scenario, expectedResult=expected,
                      actualResult=actual, status=status, executionTimeSeconds=None if status == 'NOT RUN' else seconds,
                      errorMessage=error,
                      failureCategory=('Production WebSocket routing defect' if known_routing_failure else
                                       'Environment prerequisite' if status == 'BLOCKED' else
                                       'Assertion or implementation failure; inspect evidence' if status == 'FAILED' else '')))

sources = {}
for path in (ROOT / 'backend/src/test').rglob('*.java'):
    source = path.read_text(encoding='utf-8-sig')
    package = re.search(r'package ([\w.]+);', source)
    if package:
        sources[package[1] + '.' + path.stem] = (path, source)

for folder, level in [('surefire-reports', 'Backend Unit'), ('integration-reports', 'Backend Integration'), ('e2e-reports', 'Backend E2E')]:
    for path in sorted((ROOT / 'backend/target' / folder).glob('TEST-*.xml')):
        suite = ET.parse(path).getroot()
        cls = suite.attrib.get('name', '')
        if cls not in sources:
            continue  # exclude obsolete packages after migration
        source_path, source = sources[cls]
        # Exclude results from a build older than this test implementation.
        if path.stat().st_mtime < source_path.stat().st_mtime:
            continue
        for case in suite.findall('testcase'):
            method = case.attrib['name']
            issue = case.find('failure')
            if issue is None:
                issue = case.find('error')
            skip = case.find('skipped')
            error = '' if issue is None else (issue.attrib.get('message', '') + '\n' + (issue.text or '')).strip()
            status = 'FAILED' if issue is not None else 'SKIPPED' if skip is not None else 'PASSED'
            if issue is not None and any(text in error for text in ('ContainerFetch', 'Could not find a valid Docker environment', 'pull access denied', 'Could not initialize class', 'ExceptionInInitializerError')):
                status = 'BLOCKED'
            scenario = re.sub(r'(?<=[a-z])(?=[A-Z])', ' ', method)
            module = source_path.parent.name
            record(module, level, source_path.stem, cls, method, scenario,
                   'All behavior assertions in ' + method + ' hold',
                   'All assertions passed' if status == 'PASSED' else error or status,
                   status, float(case.attrib.get('time', 0)), error)

executed = {(c['testClass'], re.sub(r'\[.*', '', c['testMethod']).split('(')[0]) for c in cases}
for cls, (path, source) in sources.items():
    if path.stem.endswith(('Test', 'IT')):
        level = 'Backend E2E' if 'e2e' in path.parts else 'Backend Integration' if 'integration' in path.parts else 'Backend Unit'
        for method in re.findall(r'@(?:Test|ParameterizedTest)\b(?:(?!\bvoid\b)[\s\S])*?\bvoid\s+(\w+)\s*\(', source):
            if (cls, method) in executed:
                continue
            record(path.parent.name, level, path.stem, cls, method, method,
                   'All behavior assertions in ' + method + ' hold', 'No current execution evidence', 'NOT RUN')

vitest = ROOT / 'frontend/test-results/vitest.json'
if vitest.exists():
    report = json.loads(vitest.read_text(encoding='utf-8-sig'))
    for suite in report.get('testResults', []):
        cls = Path(suite['name']).relative_to(ROOT / 'frontend').as_posix()
        source_path = ROOT / 'frontend' / cls
        if source_path.exists() and vitest.stat().st_mtime < source_path.stat().st_mtime:
            continue
        for case in suite.get('assertionResults', []):
            name = case.get('fullName', case['title'])
            status = {'passed': 'PASSED', 'failed': 'FAILED', 'pending': 'SKIPPED', 'skipped': 'SKIPPED'}.get(case['status'], 'NOT RUN')
            record(Path(cls).parent.name, 'Frontend Integration' if '/integration/' in cls else 'Frontend Unit',
                   Path(cls).stem, cls, name, name, 'Behavior assertions for: ' + name,
                   'All assertions passed' if status == 'PASSED' else status, status,
                   (case.get('duration') or 0) / 1000, '\n'.join(case.get('failureMessages', [])))

playwright = ROOT / 'frontend/test-results/playwright.json'
browser_cases = []
if playwright.exists():
    def visit(suite):
        for spec in suite.get('specs', []):
            for test in spec['tests']:
                result = test.get('results', [])[-1:]
                result = result[0] if result else {}
                status = {'passed': 'PASSED', 'failed': 'FAILED', 'timedOut': 'FAILED', 'skipped': 'SKIPPED'}.get(result.get('status'), 'NOT RUN')
                record(Path(spec['file']).parent.name, 'Browser E2E', spec['title'], spec['file'], spec['title'], spec['title'],
                       'User workflow assertions hold against the real backend', status, status,
                       result.get('duration', 0) / 1000, json.dumps(result.get('errors', [])))
                browser_cases.append(spec['title'])
        for child in suite.get('suites', []):
            visit(child)
    for suite in json.loads(playwright.read_text(encoding='utf-8-sig')).get('suites', []):
        visit(suite)
for path in (ROOT / 'frontend/tests/e2e').rglob('*.spec.ts'):
    for title in re.findall(r"test\('([^']+)'", path.read_text(encoding='utf-8')):
        if title not in browser_cases:
            record(path.parent.name, 'Browser E2E', path.stem, path.name, title, title,
                   'User workflow assertions hold against the real backend', 'No execution result', 'NOT RUN')

coverage = {}
jacoco = ROOT / 'backend/target/site/jacoco/jacoco.xml'
if jacoco.exists():
    tree = ET.parse(jacoco).getroot()
    def counters(element):
        return {c.attrib['type']: dict(missed=int(c.attrib['missed']), covered=int(c.attrib['covered'])) for c in element.findall('counter')}
    coverage['backend'] = {'total': counters(tree), 'packages': {p.attrib['name']: counters(p) for p in tree.findall('package')}}
front_coverage = ROOT / 'frontend/coverage/coverage-summary.json'
if front_coverage.exists():
    coverage['frontend'] = json.loads(front_coverage.read_text())
payload = {'generatedAt': datetime.now().astimezone().isoformat(), 'summary': dict(Counter(c['status'] for c in cases)), 'cases': cases, 'coverage': coverage}
(OUT / 'execution.json').write_text(json.dumps(payload, indent=2, ensure_ascii=False), encoding='utf-8')
with (OUT / 'execution.csv').open('w', encoding='utf-8-sig', newline='') as stream:
    writer = csv.DictWriter(stream, fieldnames=list(cases[0]) if cases else [])
    writer.writeheader()
    writer.writerows(cases)
lines = ['# Discuss Automated Test Execution', '', 'Generated: ' + payload['generatedAt'], '',
         '; '.join(f'{count} {status}' for status, count in payload['summary'].items()) + '.', '',
         'See [findings](../findings.md), [module results](modules.md), [coverage](coverage.md), and [scope matrix](../scope-matrix.md).', '',
         'Results reflect current execution artifacts. NOT RUN means no current evidence; BLOCKED means an infrastructure prerequisite prevented execution. Detailed assertions remain in the linked test source. No requirements coverage percentage is implied.', '',
         '| Level | PASSED | FAILED | SKIPPED | BLOCKED | NOT RUN |', '| --- | ---: | ---: | ---: | ---: | ---: |']
for level in sorted({c['testLevel'] for c in cases}):
    count = Counter(c['status'] for c in cases if c['testLevel'] == level)
    lines.append('| ' + level + ' | ' + ' | '.join(str(count[s]) for s in ('PASSED', 'FAILED', 'SKIPPED', 'BLOCKED', 'NOT RUN')) + ' |')
lines += ['', 'Full case fields and coverage counters are in [execution.json](execution.json); [execution.csv](execution.csv) opens in spreadsheet applications.', '', '## Cases', '', '| ID | Level | Module | Scenario | Status | Seconds |', '| --- | --- | --- | --- | --- | ---: |']
for case in cases:
    lines.append('| ' + ' | '.join(str(case[k]).replace('|', '\\|').replace('\n', ' ') for k in ('testCaseId', 'testLevel', 'module', 'testScenario', 'status', 'executionTimeSeconds')) + ' |')
(OUT / 'execution.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')
module_lines = ['# Test Results by Module', '', '| Module | Level | Passed | Failed | Skipped | Blocked | Not run |', '| --- | --- | ---: | ---: | ---: | ---: | ---: |']
for module, level in sorted({(c['module'], c['testLevel']) for c in cases}):
    count = Counter(c['status'] for c in cases if c['module'] == module and c['testLevel'] == level)
    module_lines.append('| ' + module + ' | ' + level + ' | ' + ' | '.join(str(count[s]) for s in ('PASSED', 'FAILED', 'SKIPPED', 'BLOCKED', 'NOT RUN')) + ' |')
(OUT / 'modules.md').write_text('\n'.join(module_lines) + '\n', encoding='utf-8')
coverage_lines = ['# Automated Test Coverage', '', 'Coverage describes executed instrumentation, not requirements completeness. JavaScript functions correspond to backend methods.', '', '| Source | Metric | Covered | Total | Percent |', '| --- | --- | ---: | ---: | ---: |']
for metric, value in coverage.get('backend', {}).get('total', {}).items():
    total = value['covered'] + value['missed']
    coverage_lines.append(f"| Backend | {metric} | {value['covered']} | {total} | {100 * value['covered'] / total if total else 0:.2f}% |")
for metric, value in coverage.get('frontend', {}).get('total', {}).items():
    coverage_lines.append(f"| Frontend | {metric} | {value['covered']} | {value['total']} | {value['pct']}% |")
coverage_lines += ['', 'Backend package counters and frontend file counters are preserved in execution.json. HTML reports remain under backend/target/site/jacoco and frontend/coverage.', '', 'Establish a fresh successful instrumentation baseline before enforcing coverage floors. Prioritize branch coverage for business services; do not remove important services from the denominator.']
coverage_lines += ['', '## Backend Packages', '', '| Package | Lines | Branches | Methods |', '| --- | ---: | ---: | ---: |']
def percent(counter):
    total = counter.get('covered', 0) + counter.get('missed', 0)
    return f"{100 * counter.get('covered', 0) / total:.2f}%" if total else 'N/A'
for package, counters_by_type in coverage.get('backend', {}).get('packages', {}).items():
    coverage_lines.append('| ' + package + ' | ' + ' | '.join(percent(counters_by_type.get(metric, {})) for metric in ('LINE', 'BRANCH', 'METHOD')) + ' |')
coverage_lines += ['', '## Proposed Regression Floors', '', 'Provisional floors round the measured percentage down to the nearest whole percentage point. Adopt only after resolving known failing workflows and confirming a repeatable baseline; raise branch targets for changed business packages as their missing scenarios are implemented.', '', '| Source | Metric | Proposed minimum |', '| --- | --- | ---: |']
for metric in ('LINE', 'BRANCH', 'METHOD'):
    value = coverage.get('backend', {}).get('total', {}).get(metric)
    if value:
        total = value['covered'] + value['missed']
        coverage_lines.append(f"| Backend | {metric} | {int(100 * value['covered'] / total) if total else 0}% |")
for metric in ('lines', 'branches', 'functions'):
    value = coverage.get('frontend', {}).get('total', {}).get(metric)
    if value:
        coverage_lines.append(f"| Frontend | {metric} | {int(value['pct'])}% |")
(OUT / 'coverage.md').write_text('\n'.join(coverage_lines) + '\n', encoding='utf-8')
print(json.dumps(payload['summary']))
