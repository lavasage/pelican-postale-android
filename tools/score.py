import math
import struct
import wave
import random
from pathlib import Path

out = Path(__file__).resolve().parents[1] / 'app/src/main/res/raw'
out.mkdir(parents=True, exist_ok=True)

def variable(number):
    result = [number & 127]
    while number > 127:
        number >>= 7
        result.insert(0, 128 | (number & 127))
    return bytes(result)

def melody(name, root, tempo, instrument, motif):
    events = [(0, bytes([0xc0, instrument])), (0, bytes([0xc1, 24])), (0, bytes([0xc2, 32])), (0, b'\xff\x51\x03' + round(60000000 / tempo).to_bytes(3, 'big'))]
    def note(start, duration, pitch, velocity, channel):
        events.extend([(start, bytes([144+channel,pitch,velocity])), (start+duration,bytes([128+channel,pitch,0]))])
    for bar, chord in enumerate([0,5,2,7,0,5,7,0]):
        for beat, interval in enumerate(motif):
            if interval >= 0:
                note(bar*384+beat*48, 42 if beat%2 else 66, root+chord+interval, 62 if beat%2 else 74, 0)
        for beat in [1,3]:
            for third in [0,4,7]:
                note(bar*384+beat*96+4,60,root-12+chord+third,45,1)
        for beat in [0,2]:
            note(bar*384+beat*96,115,root-24+chord+(7 if beat else 0),56,2)
    track=bytearray(); previous=0
    for tick,event in sorted(events,key=lambda item:item[0]):
        track.extend(variable(tick-previous)+event);previous=tick
    track.extend(variable(3072-previous)+b'\xff\x2f\x00');(out/(name+'.mid')).write_bytes(b'MThd'+struct.pack('>IHHH',6,0,1,96)+b'MTrk'+struct.pack('>I',len(track))+track)

melody('coast',62,108,24,[4,-1,7,9,7,-1,4,2]);melody('town',60,114,21,[0,4,-1,7,9,7,4,-1]);melody('alps',62,79,48,[7,-1,-1,4,2,-1,0,-1]);melody('dusk',60,70,0,[9,-1,7,-1,4,-1,-1,2]);melody('office',62,98,21,[0,-1,4,7,9,-1,7,2]);melody('rain',60,82,11,[4,-1,-1,2,7,-1,4,-1]);
for name, freqs, duration in [('bell',[988,1976,2480],.46),('catchfish',[660,990],.14),('bump',[82,109],.17),('lift',[330,494],.1)]:
    samples=[]
    for frame in range(round(duration*22050)):
        time=frame/22050;env=min(1,time/.006)*math.exp(-5*time/duration)
        value=sum(math.sin(2*math.pi*freq*time)/(index+1) for index,freq in enumerate(freqs));samples.append(round(11500*value*env))
    with wave.open(str(out/(name+'.wav')),'wb') as sound:
        sound.setparams((1,2,22050,0,'NONE','not compressed'));sound.writeframes(struct.pack('<'+'h'*len(samples),*samples))

def render(name, duration, synth, loop=False):
    rate=22050;count=round(duration*rate);rng=random.Random(name);memory=0.0;frames=bytearray()
    for index in range(count):
        time=index/rate;white=rng.uniform(-1,1);memory=.955*memory+.045*white
        fade=min(1,time/(.08 if loop else .003),(duration-time)/(.08 if loop else .016))
        sample=synth(time,white,memory)*fade
        frames.extend(struct.pack('<h',round(max(-1,min(1,sample))*29000)))
    with wave.open(str(out/(name+'.wav')),'wb') as target:
        target.setparams((1,2,rate,0,'NONE','not compressed'));target.writeframes(frames)

def pluck(time, tones, decay=13):
    return sum(math.sin(2*math.pi*pitch*(time-start))*math.exp(-decay*(time-start))*.36 for start,pitch in tones if time>=start)

render('perfect',.48,lambda t,w,n:pluck(t,[(0,784),(.062,988),(.115,1319)],13))
render('windring',.62,lambda t,w,n:n*1.8*math.sin(math.pi*t/.62)+pluck(t,[(.03,740),(.14,1109)],8))
render('springball',.35,lambda t,w,n:math.sin(2*math.pi*(165*t+250*t*t))*math.exp(-10*t)*.7)
render('landing',.17,lambda t,w,n:(n*2.6+math.sin(2*math.pi*94*t)*.36)*math.exp(-23*t))
render('splash',.38,lambda t,w,n:(.4*w+2*n)*math.exp(-9*t))
render('wing',.42,lambda t,w,n:n*3.2*(math.sin(math.pi*t/.21)**2)*math.exp(-2*t))
render('crack',.28,lambda t,w,n:(.48*w+math.sin(2*math.pi*(160*t-180*t*t))*.2)*math.exp(-17*t))
render('healing',.64,lambda t,w,n:pluck(t,[(0,523),(.13,659),(.25,784)],8))
render('postbell',.9,lambda t,w,n:pluck(t,[(0,659),(.16,784),(.31,988)],5))
render('stamp',.36,lambda t,w,n:(n*3+w*.25+math.sin(2*math.pi*81*t)*.55)*math.exp(-27*t)+(.12*w*math.exp(-18*(t-.14)) if t>.14 else 0))
render('page',.23,lambda t,w,n:(.18*w+1.8*n)*math.sin(math.pi*t/.23)**2)
render('ratchet',1.2,lambda t,w,n:(w*.34+n*.9)*math.exp(-110*(t%.1))+.08*n,True)
render('surf',6,lambda t,w,n:(1.5*n+.025*w)*(.45+.4*math.sin(math.pi*t/3)**2),True)
render('breeze',6,lambda t,w,n:n*(.52+.35*math.sin(math.pi*t/3))+.025*math.sin(2*math.pi*188*t+4*math.sin(t)),True)
render('rainbed',6,lambda t,w,n:.09*w+.38*n+.1*w*(math.sin(2*math.pi*t*7.5)**14),True)
render('square',6,lambda t,w,n:n*.48+sum(.045*math.sin(2*math.pi*(1500*t+180*t*t))*math.exp(-30*(t-start)) for start in (1.1,1.3,4.3) if t>start),True)
