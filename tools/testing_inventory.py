"""Rebuild a source-derived test inventory without reading environment secrets."""
import json, re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
files = []
for base in ('backend/src/main', 'frontend/src', 'backend/src/test', 'frontend/tests'):
    for path in sorted((ROOT / base).rglob('*')):
        if path.suffix not in ('.java', '.ts', '.tsx', '.js', '.jsx'):
            continue
        source = path.read_text(encoding='utf-8-sig')
        files.append({'path': path.relative_to(ROOT).as_posix(),
                      'lines': len(source.splitlines()),
                      'mappings': re.findall(r'@(?:Get|Post|Put|Patch|Delete|Request)Mapping[^\n]*', source),
                      'rules': [line.strip() for line in source.splitlines() if any(token in line for token in
                                ('throw new ', '@PreAuthorize', '@Lock', '@Query', '@Transactional', '@EventListener', '@Scheduled'))]})
out = ROOT / 'storage/testing'
out.mkdir(parents=True, exist_ok=True)
(out / 'source-inventory.json').write_text(json.dumps(files, indent=2, ensure_ascii=False), encoding='utf-8')
print(f'Inventoried {len(files)} source and test files')
