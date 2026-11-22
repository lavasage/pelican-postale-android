"""Picture and sound edit for the correspondence edition. Clock labels are chat times."""
from dataclasses import dataclass
from pathlib import Path

import director_cut as cut


@dataclass
class Shot:
    seconds: float
    chapter: str
    at: str
    speaker: str
    lines: tuple
    panel: dict
    media: Path | None = None
    start: float = 0
    cue: str = ""
    riding: bool = False
    score: str = ""


def still(image):
    return dict(kind="photo", image=image)


def card(image, eyebrow, headline, note):
    return dict(kind="card", image=image, eyebrow=eyebrow, headline=headline, note=note)


def dispatch(count):
    return dict(kind="dispatch", count=count)


def sequence():
    runs = sorted(cut.TAKES.glob("player-live-*.mp4"))[-4:]
    if len(runs) != 4:
        raise FileNotFoundError("This edit needs the four original player takes.")
    film = dict(kind="film")
    user, codex, editor = "制作人", "Codex", "场记"
    region = ("每个地图的音乐和障碍物都要不同，", "做成每个地图不一样的主题，不能只换背景板。")
    shots = [
        Shot(4.2, "来信", "", editor, ("以前拿骑车的鹈鹕考模型。今晚模型交卷，", "制作人掏出了安卓手机。"), film, runs[2], 5.1, "bell", True, "office"),
        Shot(4.2, "验收", "00:16", codex, ("90 秒短邮已通过 21 个模拟日期的回归检查",),
             card("courier", "测试报告　/　今日短邮", "21 个模拟日", "值班程序员觉得可以打包了。"), cue="stamp"),
        Shot(5.8, "撤项", "00:33", user, ("90s今日短邮可以不用设计，毕竟正常开一把也很快，", "90s就结束反而让人觉得莫名其妙。"),
             card("courier", "测试报告　/　十七分钟后", "项目已撤", "二十一个模拟日，没熬过现实里的十七分钟。"), cue="page"),
        Shot(3.5, "借平板", "00:54", user, ("mumu模拟器更新有点麻烦，算了，", "我贡献我的安卓平板给你测试吧"), dict(kind="devices", step=1)),
        Shot(3.3, "换手机", "01:03", user, ("平板好像连不上，你还是用手机吧",), dict(kind="devices", step=2), cue="postbell"),
        Shot(4.1, "实录", "01:08", user, ("我接着玩，你一边改一边看",), film, cut.TAKES/"player-7.mp4", 1.2, riding=True),
        Shot(4, "黄心", "01:10", user, ("我觉得这个黄色的爱心也太丑了，", "连在一起更是很奇怪，"), dict(kind="hearts"), cue="bump"),
        Shot(3.8, "借两分钟", "01:12", codex, ("等你这一局结束，告诉我什么时候可以更新手机", "并接手两分钟做最后验收？"), film, cut.TAKES/"player-9.mp4", 1.1, riding=True),
        Shot(3.6, "再看会儿", "01:12", user, ("你再观察我玩一会，要改一块都改完",), film, cut.TAKES/"player-9.mp4", 4.9, riding=True),
        Shot(5.6, "开张", "01:16", user, ("可以给鹈鹕开一个商店，可以买衣服配饰和吃的喝的。", "也可以给车子升级和加装饰。"),
             dict(kind="gallery", heading="刚才还是鱼获，现在是启动资金。", items=[("item0","穿的"),("item2","戴的"),("item6","喝的"),("bike0","骑的")]), cue="catchfish", score="town"),
        Shot(4.8, "试衣间", "01:25", user, ("你做的商店图都没有一个，全是描述，", "都没有一个试衣间，谁知道长啥样"), film, cut.TAKES/"player-4.mp4", 1.3),
        Shot(4.8, "阅读理解", "01:26", user, ("全局能做图的就不要做成文字，", "没有人会在玩休闲小游戏的时候做阅读理解的"), still("wardrobe"), cue="page"),
        Shot(2, "海岸", "01:36", user, region, film, runs[3], 8, riding=True, score="coast"),
        Shot(2, "小镇", "01:36", user, region, film, runs[2], 9, riding=True, score="town"),
        Shot(2.2, "雪山", "01:36", user, ("衣服配饰吃喝道具都要上新，符合新地图的主题",), film, runs[0], 5, riding=True, score="alps"),
        Shot(4.2, "邮票", "01:37", user, ("还有，邮票怎么得到的？", "我在玩的过程中没有感受到邮票从哪来的"), dict(kind="stamps"), cue="stamp"),
        Shot(1.3, "连发一", "01:42:04", editor, ("这三封电报，来自同一秒。",), dispatch(1), cue="postbell", score="office"),
        Shot(1.4, "连发二", "01:42:04", editor, ("这三封电报，来自同一秒。",), dispatch(2), cue="postbell"),
        Shot(2.6, "连发三", "01:42:04", editor, ("这三封电报，来自同一秒。",), dispatch(3), cue="postbell"),
        Shot(5.4, "地区手账", "01:42:07", user, ("旅行手账按地区来排，点选地区之后是", "在那个地区留下的明信片"), dispatch(4), cue="page"),
        Shot(5, "穿衣权", "01:43", user, ("只是给鹈鹕本身有的身体换了颜色而已，", "怎么可以这样对鹈鹕！"),
             card("courier", "试衣间　/　当事鸟", "怎么可以这样对鹈鹕！", "它在镜子前等了半天。我手里还拿着油漆桶。")),
        Shot(3.7, "量体", "01:43", codex, ("这只鹈鹕该有真正能穿戴的衣服。",),
             dict(kind="gallery", heading="油漆桶收走，裁缝进场。", items=[("item0","海军条纹背心"),("item1","夕照披肩"),("item2","琥珀飞行镜")]), cue="wing"),
        Shot(3.2, "暂停", "01:47", user, ("暂停界面的美术也值得升级一下",), dict(kind="pause", attempt=1), score="dusk"),
        Shot(3.3, "再暂停", "01:53", user, ("这个暂停界面还是很简陋呀",), dict(kind="pause", attempt=2), cue="bump"),
        Shot(4.8, "低头", "01:56", user, ("还要考虑到鹈鹕低头的样子，", "需要做适配，不然就穿帮了"), still("duck")),
        Shot(5.3, "服装工程", "01:57", codex, ("我会让眼镜和耳罩跟头走，背心和围裙跟躯干走，", "最后再叠回翅膀和嘴袋。"), still("wardrobe"), cue="wing"),
        Shot(4.8, "物价", "01:57", user, ("我才玩了几把就2000多条鱼了，", "感觉是无穷无尽的财富呀"), film, cut.TAKES/"player-1.mp4", 4.8, score="town"),
        Shot(5.4, "鱼获", "01:58", codex, ("你手机里现在有 2,866 条鱼，", "最近几局的鱼获里有 57、92、286 和 444 条。"), dict(kind="ledger"), cue="catchfish"),
        Shot(4.5, "露馅", "01:59", user, ("嘿，早说你有生图模型，你怎么不早点端上来，", "现在我们可以把全局的美术资产都做一次升级了"), still("first"), cue="page"),
        Shot(5.5, "退稿", "02:02", user, ("不是说你不好哦，你画得太好了，没有原来那味了",), dict(kind="proofs"), score="dusk"),
        Shot(4.6, "定稿", "", editor, ("帽檐下面那个有点愣的眼神回来了。", "好吧，我也想念它。"), still("pause")),
        Shot(3.8, "收工", "02:25", user, ("可以，今天可以暂告一段落了，下次我们继续优化",), film, runs[0], 11.2, riding=True, score="coast"),
        Shot(3.8, "对了", "02:27", user, ("对了，别忘记交付吐槽片，哈哈哈",), film, runs[1], 4.4, cue="postbell"),
        Shot(3.5, "交片", "02:38", codex, ("先交吐槽片。",), card("courier","海岸邮局　/　首次交片","24 秒","这一回，我是真的把下班时间算进去了。"), cue="stamp"),
        Shot(4.8, "嫌短", "02:41", user, ("只有24秒吗，你可以把想对我说的都说出来",), film, runs[3], 11.2, cue="bell", riding=True),
        Shot(5.8, "回邮", "02:48", codex, ("加长版已经剪到 2 分 24 秒。",), dict(kind="end"), cue="stamp"),
    ]
    assert sum(round(s.seconds * cut.FPS) for s in shots) == 4338
    return shots
