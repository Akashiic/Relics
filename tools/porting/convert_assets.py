#!/usr/bin/env python3
"""
Converts upstream (1.21.1) Relics assets to the 1.7.10 layout.

Usage: convert_assets.py <upstream-repo-root> <target-repo-root>

- lang/*.json -> lang/xx_YY.lang ("item.relics.x" keys get the 1.7.10 ".name" suffix,
  real newlines are written as the two characters \\n and expanded again by the text renderer)
- textures/item -> textures/items (1.7.10 item atlas location); other texture folders are copied as-is
- sounds (*.ogg) are copied; sounds.json is converted to the 1.7.10 schema
- shaders/particles are copied for the client renderer ports
"""
import json
import os
import shutil
import sys

src_root, dst_root = sys.argv[1], sys.argv[2]
SRC = os.path.join(src_root, 'src/main/resources/assets/relics')
DST = os.path.join(dst_root, 'src/main/resources/assets/relics')


def lang_name(code):
    lang, _, region = code.partition('_')
    return f'{lang}_{region.upper()}' if region else lang


def convert_lang():
    out_dir = os.path.join(DST, 'lang')
    os.makedirs(out_dir, exist_ok=True)
    for name in sorted(os.listdir(os.path.join(SRC, 'lang'))):
        if not name.endswith('.json'):
            continue
        with open(os.path.join(SRC, 'lang', name), encoding='utf-8') as f:
            data = json.load(f)
        lines = []
        for key, value in data.items():
            if key.startswith('item.relics.') and key.count('.') == 2:
                key += '.name'
            if key.startswith('block.relics.') and key.count('.') == 2:
                key = 'tile.relics.' + key.split('.', 2)[2] + '.name'
            if key.startswith('entity.relics.'):
                key = 'entity.relics.' + key.split('.', 2)[2] + '.name'
            value = value.replace('\r', '').replace('\n', '\\n')
            lines.append(f'{key}={value}')
        target = os.path.join(out_dir, lang_name(name[:-5]) + '.lang')
        with open(target, 'w', encoding='utf-8') as f:
            f.write('# Generated from upstream ' + name + ' by tools/porting/convert_assets.py\n')
            f.write('\n'.join(lines) + '\n')


def copy_tree(rel_src, rel_dst):
    s = os.path.join(SRC, rel_src)
    d = os.path.join(DST, rel_dst)
    if not os.path.isdir(s):
        return
    shutil.copytree(s, d, dirs_exist_ok=True)


def convert_textures():
    for entry in os.listdir(os.path.join(SRC, 'textures')):
        target = 'items' if entry == 'item' else ('blocks' if entry == 'block' else entry)
        copy_tree(os.path.join('textures', entry), os.path.join('textures', target))


def convert_sounds():
    copy_tree('sounds', 'sounds')
    path = os.path.join(SRC, 'sounds.json')
    if not os.path.isfile(path):
        return
    with open(path, encoding='utf-8') as f:
        data = json.load(f)
    out = {}
    for event, spec in data.items():
        sounds = []
        for sound in spec.get('sounds', []):
            name = sound['name'] if isinstance(sound, dict) else sound
            name = name.split(':', 1)[1] if ':' in name else name
            entry = {'name': name, 'stream': False}
            if isinstance(sound, dict):
                entry['stream'] = bool(sound.get('stream', False))
            sounds.append(entry)
        out[event] = {'category': spec.get('category', 'player'), 'sounds': sounds}
    with open(os.path.join(DST, 'sounds.json'), 'w', encoding='utf-8') as f:
        json.dump(out, f, indent=2)


if __name__ == '__main__':
    convert_lang()
    convert_textures()
    convert_sounds()
    copy_tree('shaders', 'shaders')
    copy_tree('particles', 'particles')
    print('assets converted into', DST)
