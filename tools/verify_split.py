"""Check the production jars without starting Forge (Python 3.11+, JDK 17+)."""
import argparse
import json
import re
import subprocess
import tomllib
from pathlib import Path
from zipfile import ZipFile


ROOT = 'art/arcane/auram/'
MENU = 'art.arcane.auram.client.menu.'
CATALOG = 'auram/journal-guides.json'
LANG = 'assets/auram/lang/en_us.json'
UI_LANG = 'assets/auraminterface/lang/en_us.json'


def check(condition, message):
    if not condition:
        raise ValueError(message)


def javap(jar, name, *options):
    return subprocess.check_output(['javap', '-p', *options, '-cp', jar.filename, name], text=True)


def inspect(jar, mod):
    manifest = jar.read('META-INF/MANIFEST.MF').decode().splitlines()
    meta = tomllib.loads(jar.read('META-INF/mods.toml').decode())
    entry, = meta['mods']
    version = entry['version']
    check(entry['modId'] == mod and f'Implementation-Version: {version}' in manifest, jar.filename)
    name = f'mixins.{mod}.json'
    check(f'MixinConfigs: {name}' in manifest, name)
    bundled = json.loads(jar.read('META-INF/jarjar/metadata.json'))['jars']
    check(any('mixinextras-forge' in item['path'] for item in bundled), 'Missing MixinExtras')
    for item in bundled:
        jar.getinfo(item['path'])
    config = json.loads(jar.read(name))
    jar.getinfo(config['plugin'].replace('.', '/') + '.class')
    for side in ('client', 'mixins', 'server'):
        for mixin in config[side]:
            code = jar.read((config['package'] + '.' + mixin).replace('.', '/') + '.class')
            if mod == 'auraminterface' and side != 'client':
                check(b'net/minecraft/client/' not in code, f'Client reference in {mixin}')
    refmap = json.loads(jar.read(config['refmap']))
    check(refmap['mappings'] and refmap['data']['searge'] == refmap['mappings'], config['refmap'])
    print(f'{mod} {version}: {len(refmap["mappings"])} refmap entries')
    return {dep['modId']: dep for dep in meta['dependencies'][mod]}, config, refmap['mappings']


def compare_baseline(old, core, ui, configs, mappings):
    original = json.loads(old.read('mixins.auram.json'))
    for side in ('client', 'mixins', 'server'):
        combined = [name for config in configs for name in config[side] if name != 'origin.ZeroGameRendererMixin']
        check(sorted(combined) == sorted(original[side]), f'Mixin ownership changed: {side}')
    merged = {}
    for mapping in mappings:
        for name, values in mapping.items():
            key = name.replace('/ui/mixin/', '/mixin/').replace('/origin/ZeroGameRendererMixin', '/menu/MenuGameRendererMixin')
            merged.setdefault(key, {}).update(values)
    check(merged == json.loads(old.read(original['refmap']))['mappings'], 'Injection mappings changed')
    for name in old.namelist():
        if name.startswith(('assets/', 'data/')) and not name.endswith('/') and name != LANG:
            owner, = [jar for jar in (core, ui) if name in jar.namelist()]
            check(old.read(name) == owner.read(name), name)
    kept, moved = json.loads(core.read(LANG)), json.loads(ui.read(UI_LANG))
    check(kept.keys().isdisjoint(moved) and kept | moved == json.loads(old.read(LANG)), 'Translations changed')
    check(old.read(CATALOG) == core.read(CATALOG), CATALOG)
    for channel, count in [('BookNetwork', 3), ('BookLibraryNetwork', 6)]:
        before = protocol(old, channel)
        check(len(before[1]) == count and before == protocol(ui, channel), f'{channel} wire contract changed')


def protocol(jar, channel):
    code = javap(jar, 'art.arcane.auram.books.' + channel, '-constants', '-c')
    identifiers = re.findall(r'VERSION = "\d+"|// String (?:auram|book_library|carried_books)\b', code)
    messages = re.findall(r'// class art/arcane/auram/books/\w+\$(\w+)\n\s+\d+: iconst_(\d)\n[^\n]+(PLAY_TO_\w+)', code)
    return identifiers, messages


def check_flow(ui, flow):
    graphics = 'Lnet/minecraft/client/gui/GuiGraphics;'
    frame = 'Lart/arcane/auram/client/menu/AdaptBookAnimation$Frame;'
    for target, hook, args in [('MenuMotion', 'MenuLayerMixin', 'F'),
                               ('AdaptBookLayer', 'BookLayerMixin', frame + 'Ljava/lang/Runnable;'),
                               ('AdaptBookAnimation$Frame', 'BookPose', None)]:
        consumer = javap(flow, 'art.arcane.auramflow.mixin.' + hook, '-v')
        check(f'targets=["{MENU}{target}"]' in consumer, hook)
        code = javap(ui, MENU + target, '-s')
        if args:
            check(re.findall(r' draw\(.*\);\s+descriptor: (\S+)', code) == [f'({graphics}{args})V'], target)
            check(consumer.count('method=["draw"]') == 2 and 'value="HEAD"' in consumer and 'value="RETURN"' in consumer, hook)
        else:
            for field in ('x', 'y', 'scale', 'opacity'):
                check(f'float {field};' in code and f'value="{field}"' in consumer, field)
        if target == 'AdaptBookLayer':
            for listing in (consumer, code):
                check('com.mojang.blaze3d.pipeline.TextureTarget target;' in listing, 'Flow texture shadow')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ('core', 'interface', 'flow'):
        parser.add_argument(name, type=Path)
    parser.add_argument('--baseline', type=Path, help='Compare the initial split with the last combined Core')
    args = parser.parse_args()
    with ZipFile(args.core) as core, ZipFile(args.interface) as ui, ZipFile(args.flow) as flow:
        required, core_config, core_map = inspect(core, 'auram')
        dependencies, ui_config, ui_map = inspect(ui, 'auraminterface')
        dependency = required['auraminterface']
        check(dependency['mandatory'] and dependency['side'] == 'BOTH' and dependency['ordering'] == 'AFTER'
              and 'auram' not in dependencies, 'Core must require Interface, never the reverse')
        print('Core requires Interface', dependency['versionRange'])
        if args.baseline:
            check(dependency['versionRange'] == '[1.0.0,2)', 'Initial Interface version range')
        registers = r'// Method art/arcane/auram/books/(\w+)\.register:\(\)V'
        check(re.findall(registers, javap(ui, 'art.arcane.auram.ui.AuramInterface', '-c')) ==
              ['BookNetwork', 'BookLibraryNetwork'], 'Interface channel registration order')
        check(not re.search(registers, javap(core, 'art.arcane.auram.Auram', '-c')), 'Duplicate Core registration')
        packages = [{name.rsplit('/', 1)[0] for name in jar.namelist() if name.endswith('.class')} for jar in (core, ui)]
        overlap = packages[0] & packages[1]
        check(not overlap, f'Split packages: {overlap}')
        for name in ('client/menu', 'client/controls', 'client/settings', 'books'):
            check(ROOT + name in packages[1], name)
        for name in ('client/origin/OriginClient', 'map/client/FtbMapMenu', 'origin/GuidePolicy'):
            core.getinfo(ROOT + name + '.class')
        check('origin.ZeroGameRendererMixin' in core_config['client'], 'Missing Zero hooks')
        check(CATALOG not in ui.namelist() and json.loads(core.read(CATALOG)), 'Guide catalog ownership')
        ui.getinfo('data/auram/tags/items/guide_books.json')
        for name in ui.namelist():
            if name.endswith('.class'):
                code = ui.read(name)
                if name.startswith(ROOT + 'books/') or name == ROOT + 'ui/AuramInterface.class':
                    check(b'net/minecraft/client/' not in code and b'auram/client/' not in code, name)
                if b'Mod$EventBusSubscriber;' in code:
                    check(b'auraminterface' in code and (name.startswith(ROOT + 'books/') or b'CLIENT' in code), name)
        check_flow(ui, flow)
        if args.baseline:
            with ZipFile(args.baseline) as old:
                compare_baseline(old, core, ui, (core_config, ui_config), (core_map, ui_map))
        print('Split verification passed')


if __name__ == '__main__':
    main()
