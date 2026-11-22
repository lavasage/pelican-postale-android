"""Capture short player takes while either game build is foreground."""
import subprocess
import time
from phone_qa import ADB, OUT, command

folder=OUT/"player-take"
folder.mkdir(exist_ok=True)
def in_game():
    state=command("shell","dumpsys","activity","activities")
    return any("topResumedActivity=" in line and (" fr.postale.pelican/" in line or " fr.postale.pelican.proof/" in line) for line in state.splitlines())

for index in range(4):
    if not in_game():break
    name="player-live-"+str(time.time_ns())+".mp4"
    remote="/data/local/tmp/"+name
    capture=subprocess.Popen(ADB+["shell","screenrecord","--size","1600x720","--bit-rate","7000000","--time-limit","20",remote])
    keep=True
    while capture.poll() is None:
        if not in_game():
            keep=False
            command("shell","pkill","-INT","-x","screenrecord")
            capture.wait(timeout=12)
            break
        time.sleep(.6)
    if keep and capture.returncode==0:
        command("pull",remote,str(folder/name))
        print(name,(folder/name).stat().st_size,flush=True)
    command("shell","rm","-f",remote)
    if not keep:break
