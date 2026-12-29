# -*- coding: utf-8 -*-
import json
import os
import re
import xml.etree.ElementTree as ET

LANGS = ['uk', 'cs', 'el', 'ro', 'hu', 'da', 'fi', 'nb', 'ms', 'bn']


def escape_android_xml(s: str) -> str:
    # Escape backslashes ONLY if not already \n, \t, \', \", \@, \?
    # Simpler: in Python dicts/JSON we store literal Unicode strings (using \n for real newlines).
    s = s.replace('\\', '\\\\')
    s = s.replace('\n', '\\n')
    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    s = s.replace("'", "\\'")
    s = s.replace('"', '\\"')
    if s.startswith('@') or s.startswith('?'):
        s = '\\' + s
    return s


def extract_specifiers(s: str):
    cleaned = s.replace('%%', '')
    return sorted(re.findall(r'%[0-9]+\$(?:\.[0-9]+)?[sdfo]', cleaned))


def main():
    base_items = json.load(open('tools/en_strings_manifest.json', encoding='utf-8'))
    base_dict = dict(base_items)

    for lang in LANGS:
        json_path = os.path.join('tools', 'locales', f'{lang}.json')
        if not os.path.exists(json_path):
            print(f'[SKIP] {json_path} does not exist yet')
            continue
        data = json.load(open(json_path, encoding='utf-8'))
        missing = [k for k, _ in base_items if k not in data]
        extra = [k for k in data if k not in base_dict]
        if missing or extra:
            raise SystemExit(
                f'Key mismatch in {lang}: missing={len(missing)} {missing[:5]}, extra={len(extra)} {extra[:5]}'
            )

        out_dir = os.path.join('app', 'src', 'main', 'res', f'values-{lang}')
        os.makedirs(out_dir, exist_ok=True)
        out_path = os.path.join(out_dir, 'strings.xml')

        with open(out_path, 'w', encoding='utf-8') as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n')
            f.write('<resources>\n')
            for k, en_val in base_items:
                val = data[k]
                if not isinstance(val, str) or not val.strip():
                    raise SystemExit(f'Empty/non-str value for {lang}.{k}')
                en_specs = extract_specifiers(en_val.replace('\\n', '\n'))
                val_specs = extract_specifiers(val)
                if en_specs != val_specs:
                    raise SystemExit(
                        f'Specifier mismatch in {lang}.{k}: expected {en_specs}, got {val_specs} | EN={en_val!r} TR={val!r}'
                    )
                # Ensure formatted strings do not contain unescaped single %
                if en_specs:
                    stripped = re.sub(r'%[0-9]+\$(?:\.[0-9]+)?[sdfo]', '', val.replace('%%', ''))
                    if '%' in stripped:
                        val = re.sub(r'(?<!%)%(?![0-9]+\$(?:\.[0-9]+)?[sdfo]|%)', '%%', val)
                escaped = escape_android_xml(val)
                f.write(f'    <string name="{k}">{escaped}</string>\n')
            f.write('</resources>\n')

        # Validate generated XML parses cleanly
        parsed = ET.parse(out_path).getroot()
        parsed_count = len(parsed.findall('string'))
        assert parsed_count == len(base_items), f'{lang} parsed {parsed_count} != {len(base_items)}'
        print(f'[OK] {out_path}: {parsed_count} strings validated')


if __name__ == '__main__':
    main()
