import json

modid = 'akatzumapick'
MODID = 'AkatZumaPick'
mod_group_id = 'top.z227.pick'


lines = []
#修改gradle.properties
with open('gradle.properties', 'r') as f:
    while line := f.readline():
        if line.startswith('mod_id='):
            line = f'mod_id={modid}\n'
            print(line)
        if line.startswith('mod_name='):
            line = f'mod_name={MODID}\n'
            print(line)
        if line.startswith('mod_group_id='):
            line = f'mod_group_id={mod_group_id}\n'
            print(line)
        lines.append(line)

with open('gradle.properties', 'w') as f:
    f.writelines(lines)


#修改mixins.json
with open('src/main/resources/akatzuma-fix-stack.mixins.json', 'r') as f:
    data = json.load(f)
    data['mixins'] = []

with open('src/main/resources/akatzuma-fix-stack.mixins.json', 'w') as f:
    json.dump(data, f, indent=4)


