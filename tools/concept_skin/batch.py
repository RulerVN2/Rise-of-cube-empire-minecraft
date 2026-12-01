import sys,os
sys.path.insert(0,'.'); sys.path.insert(0,'..')
from conv import convert
from PIL import Image
J=[('../c26/Human/Swordman.png','swordsman',(44,22)),('../c26/Human/Cavalry.png','cavalry',(44,22)),('../c26/Human/Musketeer.png','musketeer',(44,22)),
 ('../c26/Human/Rocket_Soldier.png','rocket_soldier',(44,22)),('../c26/Human/Field_Medic.png','field_medic',(44,22)),('../c26/Human/Peasant.png','worker',(44,22)),
 ('../ni/Nomad/Slave.png','slave',(44,22)),('../ni/Nomad/Axeman.png','axeman',(40,46)),('../ni/Nomad/Crossbowman.png','crossbowman',(40,46)),
 ('../ni/Nomad/Raider.png','raider',(40,46)),('../ni/Nomad/Summoner.png','summoner',(40,46)),('../ni/Nomad/Mounted_Crossbowman.png','mounted_crossbowman',(40,46))]
os.makedirs('out',exist_ok=True)
for p,n,uv in J:
    sk,S=convert(p,uv); sk.save('out/%s_skin.png'%n); print(n,'mounted' if S.mounted else 'ok',[ (v[1]-v[0]+1) for v in S.v])
