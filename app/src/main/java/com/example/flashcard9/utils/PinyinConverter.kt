package com.example.flashcard9.utils

object PinyinConverter {
    private val pinyinMap = mapOf<String, String>(
        "啊" to "ā", "阿" to "ā", "哎" to "āi", "唉" to "āi", "安" to "ān", "按" to "àn", "暗" to "àn", "八" to "bā", "吧" to "ba",
        "白" to "bái", "百" to "bǎi", "拜" to "bài", "班" to "bān", "般" to "bān", "半" to "bàn", "办" to "bàn", "帮" to "bāng",
        "包" to "bāo", "报" to "bào", "杯" to "bēi", "北" to "běi", "本" to "běn", "比" to "bǐ", "笔" to "bǐ", "毕" to "bì",
        "闭" to "bì", "边" to "biān", "便" to "biàn", "变" to "biàn", "表" to "biǎo", "别" to "bié", "病" to "bìng", "不" to "bù",
        "才" to "cái", "菜" to "cài", "参" to "cān", "草" to "cǎo", "层" to "céng", "茶" to "chá", "差" to "chà", "长" to "cháng",
        "场" to "chǎng", "唱" to "chàng", "朝" to "cháo", "车" to "chē", "陈" to "chén", "成" to "chéng", "城" to "chéng",
        "吃" to "chī", "出" to "chū", "除" to "chú", "处" to "chù", "穿" to "chuān", "船" to "chuán", "窗" to "chuāng",
        "床" to "chuáng", "春" to "chūn", "词" to "cí", "次" to "cì", "从" to "cóng", "错" to "cuò", "答" to "dá", "打" to "dǎ",
        "大" to "dà", "代" to "dài", "带" to "dài", "待" to "dài", "单" to "dān", "但" to "dàn", "淡" to "dàn", "当" to "dāng",
        "党" to "dǎng", "导" to "dǎo", "到" to "dào", "道" to "dào", "得" to "dé", "的" to "de", "等" to "děng", "低" to "dī",
        "滴" to "dī", "底" to "dǐ", "地" to "de", "第" to "dì", "点" to "diǎn", "电" to "diàn", "店" to "diàn",
        "定" to "dìng", "丢" to "diū", "东" to "dōng", "冬" to "dōng", "懂" to "dǒng", "动" to "dòng", "都" to "dōu",
        "读" to "dú", "短" to "duǎn", "对" to "duì", "多" to "duō", "饿" to "è", "儿" to "ér", "而" to "ér", "耳" to "ěr",
        "二" to "èr", "发" to "fā", "法" to "fǎ", "饭" to "fàn", "方" to "fāng", "房" to "fáng", "放" to "fàng", "飞" to "fēi",
        "非" to "fēi", "费" to "fèi", "分" to "fēn", "风" to "fēng", "封" to "fēng", "夫" to "fū", "服" to "fú", "父" to "fù",
        "付" to "fù", "复" to "fù", "该" to "gāi", "改" to "gǎi", "盖" to "gài", "干" to "gàn", "感" to "gǎn", "敢" to "gǎn",
        "刚" to "gāng", "高" to "gāo", "搞" to "gǎo", "告" to "gào", "哥" to "gē", "歌" to "gē", "各" to "gè", "给" to "gěi",
        "跟" to "gēn", "更" to "gèng", "工" to "gōng", "公" to "gōng", "共" to "gòng", "狗" to "gǒu", "够" to "gòu",
        "姑" to "gū", "古" to "gǔ", "骨" to "gǔ", "故" to "gù", "顾" to "gù", "瓜" to "guā", "挂" to "guà", "怪" to "guài",
        "关" to "guān", "观" to "guān", "官" to "guān", "管" to "guǎn", "馆" to "guǎn", "惯" to "guàn", "光" to "guāng",
        "广" to "guǎng", "规" to "guī", "贵" to "guì", "国" to "guó", "果" to "guǒ", "过" to "guò", "还" to "hái", "孩" to "hái",
        "海" to "hǎi", "害" to "hài", "含" to "hán", "汉" to "hàn", "汗" to "hàn", "好" to "hǎo", "号" to "hào", "喝" to "hē",
        "河" to "hé", "和" to "hé", "黑" to "hēi", "很" to "hěn", "红" to "hóng", "后" to "hòu", "候" to "hòu", "湖" to "hú",
        "护" to "hù", "花" to "huā", "划" to "huà", "画" to "huà", "话" to "huà", "坏" to "huài", "欢" to "huān", "还" to "huán",
        "换" to "huàn", "黄" to "huáng", "回" to "huí", "会" to "huì", "婚" to "hūn", "火" to "huǒ", "或" to "huò",
        "机" to "jī", "鸡" to "jī", "级" to "jí", "急" to "jí", "几" to "jǐ", "己" to "jǐ", "记" to "jì", "计" to "jì",
        "济" to "jì", "寄" to "jì", "家" to "jiā", "加" to "jiā", "假" to "jiǎ", "价" to "jià", "架" to "jià", "间" to "jiān",
        "建" to "jiàn", "件" to "jiàn", "见" to "jiàn", "健" to "jiàn", "江" to "jiāng", "讲" to "jiǎng", "交" to "jiāo",
        "教" to "jiào", "角" to "jiǎo", "脚" to "jiǎo", "叫" to "jiào", "接" to "jiē", "街" to "jiē", "节" to "jié",
        "结" to "jié", "姐" to "jiě", "解" to "jiě", "介" to "jiè", "界" to "jiè", "金" to "jīn", "今" to "jīn", "进" to "jìn",
        "近" to "jìn", "京" to "jīng", "经" to "jīng", "睛" to "jīng", "静" to "jìng", "九" to "jiǔ", "久" to "jiǔ",
        "旧" to "jiù", "就" to "jiù", "举" to "jǔ", "句" to "jù", "具" to "jù", "据" to "jù", "决" to "jué", "绝" to "jué",
        "觉" to "jué", "军" to "jūn", "开" to "kāi", "看" to "kàn", "康" to "kāng", "考" to "kǎo", "靠" to "kào", "科" to "kē",
        "可" to "kě", "渴" to "kě", "克" to "kè", "刻" to "kè", "客" to "kè", "课" to "kè", "空" to "kōng", "口" to "kǒu",
        "哭" to "kū", "苦" to "kǔ", "块" to "kuài", "快" to "kuài", "筷" to "kuài", "宽" to "kuān", "况" to "kuàng",
        "拉" to "lā", "蓝" to "lán", "篮" to "lán", "老" to "lǎo", "了" to "le", "累" to "lèi", "冷" to "lěng", "离" to "lí",
        "里" to "lǐ", "礼" to "lǐ", "理" to "lǐ", "力" to "lì", "历" to "lì", "立" to "lì", "利" to "lì", "丽" to "lì",
        "例" to "lì", "连" to "lián", "脸" to "liǎn", "练" to "liàn", "两" to "liǎng", "辆" to "liàng", "亮" to "liàng",
        "量" to "liàng", "料" to "liào", "列" to "liè", "林" to "lín", "临" to "lín", "零" to "líng", "灵" to "líng",
        "留" to "liú", "流" to "liú", "六" to "liù", "龙" to "lóng", "楼" to "lóu", "路" to "lù", "绿" to "lǜ",
        "妈" to "mā", "马" to "mǎ", "吗" to "ma", "买" to "mǎi", "卖" to "mài", "满" to "mǎn", "慢" to "màn", "忙" to "máng",
        "猫" to "māo", "毛" to "máo", "么" to "me", "没" to "méi", "美" to "měi", "每" to "měi", "门" to "mén", "米" to "mǐ",
        "面" to "miàn", "民" to "mín", "明" to "míng", "名" to "míng", "末" to "mò", "目" to "mù", "拿" to "ná", "哪" to "nǎ",
        "那" to "nà", "男" to "nán", "南" to "nán", "难" to "nán", "脑" to "nǎo", "呢" to "ne", "内" to "nèi", "能" to "néng",
        "你" to "nǐ", "年" to "nián", "念" to "niàn", "您" to "nín", "牛" to "niú", "弄" to "nòng", "女" to "nǚ",
        "暖" to "nuǎn", "怕" to "pà", "排" to "pái", "派" to "pài", "旁" to "páng", "胖" to "pàng", "跑" to "pǎo",
        "朋" to "péng", "皮" to "pí", "篇" to "piān", "便宜" to "piányi", "票" to "piào", "漂" to "piào", "漂亮" to "piàoliang",
        "乒" to "pīng", "瓶" to "píng", "苹果" to "píngguǒ", "破" to "pò", "七" to "qī", "骑" to "qí", "其" to "qí",
        "奇" to "qí", "齐" to "qí", "期" to "qī", "起" to "qǐ", "气" to "qì", "器" to "qì", "前" to "qián", "钱" to "qián",
        "强" to "qiáng", "墙" to "qiáng", "桥" to "qiáo", "巧" to "qiǎo", "切" to "qiē", "且" to "qiě", "轻" to "qīng",
        "青" to "qīng", "清" to "qīng", "请" to "qǐng", "庆" to "qìng", "秋" to "qiū", "球" to "qiú", "去" to "qù",
        "取" to "qǔ", "全" to "quán", "却" to "què", "确" to "què", "然" to "rán", "让" to "ràng", "热" to "rè", "人" to "rén",
        "认" to "rèn", "任" to "rèn", "日" to "rì", "容" to "róng", "肉" to "ròu", "三" to "sān", "伞" to "sǎn", "山" to "shān",
        "商" to "shāng", "上" to "shàng", "少" to "shǎo", "蛇" to "shé", "舍" to "shě", "设" to "shè", "社" to "shè",
        "身" to "shēn", "深" to "shēn", "什" to "shén", "神" to "shén", "生" to "shēng", "声" to "shēng", "省" to "shěng",
        "胜" to "shèng", "师" to "shī", "失" to "shī", "诗" to "shī", "十" to "shí", "什" to "shí", "石" to "shí",
        "时" to "shí", "实" to "shí", "识" to "shí", "食" to "shí", "史" to "shǐ", "使" to "shǐ", "始" to "shǐ", "是" to "shì",
        "市" to "shì", "事" to "shì", "试" to "shì", "室" to "shì", "收" to "shōu", "手" to "shǒu", "守" to "shǒu",
        "受" to "shòu", "书" to "shū", "舒" to "shū", "输" to "shū", "熟" to "shú", "数" to "shù", "树" to "shù", "双" to "shuāng",
        "谁" to "shuí", "水" to "shuǐ", "睡" to "shuì", "说" to "shuō", "思" to "sī", "死" to "sǐ", "四" to "sì", "送" to "sòng",
        "所" to "suǒ", "他" to "tā", "她" to "tā", "它" to "tā", "太" to "tài", "台" to "tái", "态" to "tài", "谈" to "tán",
        "汤" to "tāng", "糖" to "táng", "躺" to "tǎng", "烫" to "tàng", "特" to "tè", "疼" to "téng", "提" to "tí", "题" to "tí",
        "体" to "tǐ", "天" to "tiān", "田" to "tián", "甜" to "tián", "条" to "tiáo", "跳" to "tiào", "听" to "tīng", "挺" to "tǐng",
        "通" to "tōng", "同" to "tóng", "桶" to "tǒng", "痛" to "tòng", "头" to "tóu", "图" to "tú", "土" to "tǔ", "团" to "tuán",
        "推" to "tuī", "腿" to "tuǐ", "脱" to "tuō", "外" to "wài", "完" to "wán", "玩" to "wán", "晚" to "wǎn", "碗" to "wǎn",
        "万" to "wàn", "网" to "wǎng", "往" to "wǎng", "忘" to "wàng", "王" to "wáng", "为" to "wèi", "位" to "wèi",
        "味" to "wèi", "文" to "wén", "问" to "wèn", "我" to "wǒ", "握" to "wò", "五" to "wǔ", "午" to "wǔ", "物" to "wù",
        "西" to "xī", "吸" to "xī", "希" to "xī", "习" to "xí", "洗" to "xǐ", "系" to "xì", "下" to "xià", "夏" to "xià",
        "先" to "xiān", "鲜" to "xiān", "现" to "xiàn", "线" to "xiàn", "限" to "xiàn", "香" to "xiāng", "相" to "xiāng",
        "想" to "xiǎng", "向" to "xiàng", "像" to "xiàng", "项" to "xiàng", "小" to "xiǎo", "校" to "xiào", "笑" to "xiào",
        "些" to "xiē", "鞋" to "xié", "写" to "xiě", "谢" to "xiè", "心" to "xīn", "新" to "xīn", "信" to "xìn", "星" to "xīng",
        "行" to "xíng", "形" to "xíng", "性" to "xìng", "姓" to "xìng", "休" to "xiū", "修" to "xiū", "需" to "xū", "许" to "xǔ",
        "续" to "xù", "学" to "xué", "雪" to "xuě", "血" to "xuè", "牙" to "yá", "眼" to "yǎn", "演" to "yǎn", "羊" to "yáng",
        "阳" to "yáng", "样" to "yàng", "药" to "yào", "要" to "yào", "也" to "yě", "页" to "yè", "夜" to "yè", "一" to "yī",
        "衣" to "yī", "医" to "yī", "宜" to "yí", "已" to "yǐ", "以" to "yǐ", "意" to "yì", "艺" to "yì", "因" to "yīn",
        "阴" to "yīn", "音" to "yīn", "英" to "yīng", "迎" to "yíng", "赢" to "yíng", "影" to "yǐng", "硬" to "yìng", "用" to "yòng",
        "优" to "yōu", "由" to "yóu", "游" to "yóu", "有" to "yǒu", "友" to "yǒu", "右" to "yòu", "又" to "yòu", "鱼" to "yú",
        "于" to "yú", "雨" to "yǔ", "语" to "yǔ", "玉" to "yù", "元" to "yuán", "远" to "yuǎn", "院" to "yuàn", "愿" to "yuàn",
        "月" to "yuè", "云" to "yún", "运" to "yùn", "再" to "zài", "在" to "zài", "早" to "zǎo", "怎" to "zěn", "站" to "zhàn",
        "张" to "zhāng", "找" to "zhǎo", "照" to "zhào", "这" to "zhè", "真" to "zhēn", "正" to "zhèng", "政" to "zhèng",
        "知" to "zhī", "只" to "zhǐ", "指" to "zhǐ", "至" to "zhì", "制" to "zhì", "中" to "zhōng", "种" to "zhǒng",
        "重" to "zhòng", "周" to "zhōu", "州" to "zhōu", "主" to "zhǔ", "助" to "zhù", "住" to "zhù", "祝" to "zhù",
        "注" to "zhù", "抓" to "zhuā", "准" to "zhǔn", "桌" to "zhuō", "子" to "zi", "字" to "zì", "自" to "zì", "走" to "zǒu",
        "嘴" to "zuǐ", "最" to "zuì", "昨" to "zuó", "作" to "zuò", "做" to "zuò", "坐" to "zuò", "儒" to "rú", "小" to "xiǎo"
    )

    fun convert(text: String): String {
        if (text.isEmpty()) return ""
        val result = StringBuilder()
        var i = 0
        while (i < text.length) {
            var found = false
            for (len in 4 downTo 1) {
                if (i + len <= text.length) {
                    val sub = text.substring(i, i + len)
                    if (pinyinMap.containsKey(sub)) {
                        result.append(pinyinMap[sub]).append(" ")
                        i += len
                        found = true
                        break
                    }
                }
            }
            if (!found) {
                val charStr = text[i].toString()
                if (pinyinMap.containsKey(charStr)) {
                    result.append(pinyinMap[charStr]).append(" ")
                } else {
                    result.append(text[i])
                }
                i++
            }
        }
        return result.toString().trim()
    }
}
