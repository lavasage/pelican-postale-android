package fr.postale.pelican;

final class Outfitters {
    static final int COAT=0, ACCESSORY=1, TRIM=2, MEAL=3, KIT=4;
    static final Outfitters[] STOCK={
        new Outfitters("海军条纹背心","蓝白横纹，穿在翅膀下面。",128,COAT),
        new Outfitters("夕照披肩","一条陶红色的格纹披肩。",168,COAT),
        new Outfitters("琥珀飞行镜","茶色圆镜，挡一挡海上的风。",148,ACCESSORY),
        new Outfitters("蓝湾车旗","车尾升起一面燕尾小旗。",96,TRIM),
        new Outfitters("柠檬邮花","车篮前别上金色小花。",118,TRIM),
        new Outfitters("面包师的三明治","旅行或漫游出发时，前 12 秒有碰撞保护。",36,MEAL),
        new Outfitters("冰镇柠檬水","旅行或漫游出发时，鲜度从 95 开始。",28,MEAL),
        new Outfitters("轻量轮组","每级车铃冷却 −0.4 秒",160,KIT),
        new Outfitters("果农围裙","柠檬黄亚麻 · 绿叶口袋",218,COAT),
        new Outfitters("柑橘胸针","胸前的一枚小金果",156,ACCESSORY),
        new Outfitters("柠檬挞","出发带 4 条鱼，鲜度 88",48,MEAL),
        new Outfitters("薄荷苏打","出发顺风 8 秒",36,MEAL),
        new Outfitters("雪脊斗篷","松针绿羊毛 · 雪白滚边",298,COAT),
        new Outfitters("雪线耳罩","红绒耳罩 · 奶油色头梁",228,ACCESSORY),
        new Outfitters("山屋奶酪","出发获得一格额外体力",64,MEAL),
        new Outfitters("热可可","出发获得一级保鲜纸",52,MEAL),
        new Outfitters("集市保鲜袋","旅行出发获得一级大鱼篓",44,MEAL),
        new Outfitters("雪线暖手包","旅行或漫游出发时，顺风 12 秒。",58,MEAL),
        new Outfitters("防潮信封","旅行或漫游出发时，获得一级保鲜纸。",32,MEAL)
    };
    final String name,detail;final int basePrice,group;
    Outfitters(String name,String detail,int price,int group){this.name=name;this.detail=detail;this.basePrice=price;this.group=group;}
    int cost(int level){return group==KIT?basePrice+level*145:basePrice;}
    static int chapter(int id){return id<8||id==18?0:id<12||id==16?1:2;}
    static int equip(int look,int group,int id){
        int shift=group*4;return (look&~(15<<shift))|((id+1)<<shift);
    }
    static int worn(int look,int group){return ((look>>(group*4))&15)-1;}
    static void provision(Ride ride,int look,int meal,int kit){
        ride.look=look;
        if(ride.mode==Ride.ENDLESS)return;
        ride.wheelKit=Math.max(0,Math.min(3,kit));
        if(meal==5)ride.invulnerable=12;
        if(meal==6)ride.fresh=95;
        if(meal==10){ride.credit(4);ride.fresh=88;}
        if(meal==11)ride.boost=8;
        if(meal==14){ride.levels[21]=1;ride.hearts=4;}
        if(meal==15||meal==18)ride.levels[6]=Math.max(ride.levels[6],1);
        if(meal==16)ride.levels[8]=Math.max(ride.levels[8],1);
        if(meal==17)ride.boost=12;
    }
}
