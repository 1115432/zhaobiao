# [璧勬枡]鐗堟湰绠＄悊椤甸潰鍥炴粴BUG淇娴嬭瘯鎶ュ憡[涓氬姟]

## 娴嬭瘯瀵硅薄
鐗堟湰绠＄悊椤甸潰鍙婂崗鍚岀紪杈戦〉闈?

## 娴嬭瘯鏃堕棿
2026-06-12

## 鍘熷BUG
1. 鐗堟湰缂栧彿娣蜂贡鏈夐噸鍚?
2. 鍥炴粴鍚庡崗鍚岀紪杈戦〉闈㈠唴瀹逛笉鏄剧ず

## BUG鏍瑰洜
1. 鐗堟湰鍙风敤currentVersion+1璁＄畻锛屽洖婊氬悗閲嶅
2. ensureHtmlFormat鏂规硶鏈畾涔夊鑷村唴瀹逛负undefined

## 淇鏂规
1. 鍚庣鏀圭敤MAX(version_no)+1纭繚鐗堟湰鍙峰崟璋冮€掑
2. 鍓嶇娣诲姞ensureHtmlFormat鏂规硶锛岀函鏂囨湰杞琀TML閫傞厤Quill

## 淇鏂囦欢
- BidDocVersionMapper.java/xml锛氭柊澧瀞electMaxVersionNo
- DocVersionServiceImpl.java锛歳ollbackVersion鐢∕AX+1
- CollabEditServiceImpl.java锛歴aveDocument鐢∕AX+1
- version/index.vue锛氭柊澧炲姣旀寜閽€佹竻绌烘暟鎹€侀敊璇鐞?
- edit/index.vue锛氭坊鍔爀nsureHtmlFormat鏂规硶

## 娴嬭瘯缁撴灉
- 鐗堟湰鍙烽€掑鏃犻噸澶嶏細閫氳繃
- 鐗堟湰鍥炴粴鍔熻兘锛氶€氳繃
- 鍗忓悓缂栬緫鍐呭鏄剧ず锛氶€氳繃
- 鍥炴粴寮圭獥鍏抽棴锛氶€氳繃
- 鐗堟湰瀵规瘮鍏ュ彛锛氶€氳繃

## 缁撹
鏍稿績BUG宸插叏閮ㄤ慨澶?

