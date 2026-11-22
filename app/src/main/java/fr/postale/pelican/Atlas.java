package fr.postale.pelican;

final class Atlas {
    static final String[] REGION = {"蔚蓝海岸", "柠檬小镇", "阿尔卑斯来信"};
    static final String[] PLACE = {"Côte d’Azur", "Menton", "Les Alpes"};
    static final String[] LETTER = {"把第一封信送到海角的白塔。", "石板街上的面包师，正等着海边的来信。", "山口的积雪未化，林间邮局还亮着灯。"};
    static final String[] ROAD = {"栈桥与海风圈", "石板坡道与高空鱼群", "雪脊、阵风与长下坡"};
    static final int[] GOAL = {6000, 6800, 7500};
    static final String[] BIKE = {"海岸邮差号", "柠檬轻骑号", "阿尔卑斯号", "午夜特快号"};
    static final String[] HANDLING = {"均衡 · 初次出海的好伙伴", "轻盈 · 起跳更高，巡航稍慢", "稳健 · 湿滑路面抓地更好", "迅捷 · 巡航更快，受撞保护更短"};
    static final int[] PRICE = {0, 12, 22, 32};
    static final String[] MODE = {"旅行投递", "无尽骑行", "自由漫游"};
    static final String[] WEATHER = {"晴朗", "细雨", "海雾", "飘雪", "阵风"};
    static final String[] FAMILY = {"追风者", "沙丁鱼专家", "叮铃骑士", "山地邮差"};
    static final String[] PERK = {"轻羽", "借风", "双翼", "回旋气流", "风信子", "候鸟", "保鲜纸", "银鳞", "大鱼篓", "金色鱼饵", "连续签收", "鲜鱼早餐", "快铃", "长鸣", "铜铃邮差", "破浪", "铃声回响", "清道夫", "弹簧座", "防滑胎", "着陆章", "备用邮袋", "山口驿券", "压弯"};
    static final String[] EFFECT = {"滑翔下降速度减慢", "穿过风圈延长顺风加速", "每次腾空可再跳一次", "穿圈后重新获得空中跳跃", "穿圈补回鱼篓鲜度", "滑翔两秒获得一条鱼", "鱼篓鲜度流失减慢", "精准接鱼额外获得鱼", "接鱼范围扩大", "金鱼更常出现", "每五次连续接鱼奖励三条", "精准接鱼十次补一颗心", "缩短冲刺冷却", "延长冲刺时间", "破障后获得两条鱼", "冲刺结束后保留加速", "穿圈缩短冲刺冷却", "破障后补充鲜度", "沙滩球弹跳更高", "减轻雨雪打滑", "精准落地获得两条鱼", "立即增加一颗心及生命上限", "沿途补给额外恢复体力和鲜度", "速降着地后短时加速"};
    static final int[] CAP = {2,2,1,1,2,1,2,2,2,2,1,1,2,2,2,1,2,2,2,2,1,1,2,1};
    static boolean compatible(int index, int[] levels) {
        return levels[index]<CAP[index] && !(index==13 && levels[12]>0 || index==12 && levels[13]>0);
    }
    private Atlas() {}
}
