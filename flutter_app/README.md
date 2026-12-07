# 书影温故 (Reel & Read) · Flutter 三端版

## 网页渠道规则（2026-11-06 最新授权）

下一版 iOS、Google Play 使用 `https://leihaocs.github.io/app-pages/shuying/`；鸿蒙和所有国内安卓（含华为安卓、direct）统一使用 `https://bookmovie-revisit.cn/`，隐私和帮助路径分别为 `privacy.html`、`support.html`。应用内帮助页展示、复制和实际打开共用原生渠道配置，隐私正文继续支持离线查看。

本轮仅修改代码、测试期望和发布资料，**不编译、不出包、不安装**；App 内新链接随下次出包带入。商店后台按[双站与渠道配置](../store/隐私支持网页双站与渠道配置-2026-11-06.md)填写，构建号保持原约定。

## 当前源码进度（2026-11-07）

用户确认全部备案已完成，软著仍在流程；iOS、华为原生鸿蒙、华为安卓、vivo 已上架，Google Play 已注册付费，后续按封闭测试与免费首发路线准备。最新状态见[上架台账](../store/当前上架待办-2026-10-24.md)和[个人主体安卓发布计划](../store/个人主体安卓发布计划-2026-11-05.md)。

用户最新指定所有平台正式构建号基线为 **6**，后续候选构建固定 **7**。Android / 鸿蒙候选为 `1.0.0(7)`；iOS 保持营销版本 `1.0.1`、候选为 `1.0.1(7)`。版本规则在 `tool/build_version.sh`，重复编译不累加；旧误升号包不改写。**本轮只改源码，不编译、安装、上传或发布**；旧包和在架版本不包含后续源码改动。

当前源码包含四个固定 Tab、设置说明、互斥分类、统计范围、日期动态、随系统主题、十分制评分与新书初始状态。在读/再次阅读卡片按百分比进度、页数、时长只显示一项，重读标明次数；详情同时显示本轮累计进度、页数和时长，支持独立纠正累计值。78 项回归与静态分析通过；[最新记录](../store/书籍累计数据与鸿蒙7验证-2026-10-30.md)。不同日期安装包并不自动包含后续源码修改。

11 月 6 日修复数据增长、备份冲突、进度重算与支付等待问题，加入搜索、免费月度回顾和基础卡片，已交付独立安卓与鸿蒙测试包。11 月 7 日继续补齐标签/评分组合筛选、Pro 任意日期回顾/跨年对比/重读重看对照、三端 PNG/PDF 保存与卡片分享、大备份确认、上一份本机副本恢复及 Play 已确认买断权益的加密离线缓存。国内安卓、鸿蒙按用户选择提供高级预览，暂不开放购买；现有价格、商品和购买开关未改。实现与待验收边界见[整体建议落实清单](../store/整体建议落实清单-2026-11-07.md)。

首次安装：iOS / Google Play 保留样例；HarmonyOS / 国内安卓 direct（含华为安卓）为空。已有记录不覆盖，清空后不自动补回。当前源码新备份 **schema 3**（含标签），兼容导入 schema 1/2/3；旧应用不能导入 schema 3，旧五星评分只换算一次。JSON 备份与合并继续免费，不携带 Pro 权益。外部导入默认 20 MiB，只有用户明确确认大文件才跳过限制；本机合法记录读取不受该外部限制。

隐私正文与根目录隐私/帮助网页已更新为 2026-11-07 源码草稿，说明本机购买凭证缓存和主动报告分享；尚未部署网页。下次发布应将应用内正文及对应渠道网页一起更新，升级后的隐私确认保留书影记录。新增回归用例尚未执行；静态检查不能代替后续三端文件选择器、真机分享和真实购买验收。

Git 同步源码、文档和资源；安装包、SDK 缓存、密钥及本机私有签名配置不入库。以下早期日期段落只作历史与环境参考。

> 2026-10-21 交接：Mac 是唯一主构建环境，Windows 仅辅助软著申请、浏览器商店配置及文档整理。当前先提交软著，与备案并行，再完成 iOS Pro 商品配置；Apple 协议/银行/税表已就绪，购买测试及商品配置未确认完成。办公室请先阅读 [Windows 接手清单](../store/Windows接手与软著准备清单.md)。不在 Windows 修改源码、依赖、包名、版本或签名；下方较早状态以根目录发布手册顶部为准。

一套 Dart 代码，同时构建 **iOS / Android / HarmonyOS**。

| 项 | 值 |
|---|---|
| 中文名 | 书影温故 |
| 英文名 | Reel & Read |
| Android applicationId / iOS Bundle ID | `com.bookmovie.revisit.app` |
| HarmonyOS bundleName | `com.bookmovie.revisit.app.hm` |

> 📌 **发布前的全部流程只查这一份**：仓库根目录 [`发布前操作手册.md`](../发布前操作手册.md)
> ——开发者账号注册、软著、App 备案、隐私政策、商店提交，以及 Mac 构建、浏览器办理和真机验收的分工、
> 去哪个网页、什么顺序，都在里面（含软著材料模板与隐私政策全文附录）。

- 记录每本书的阅读轨迹：页数、时长、进度、多轮重读
- 书籍状态：想读 / 在读 / 再次阅读 / 已读 N 次
- 记录每部电影：想看 / 已看一次 / 多次观看，互斥分类，含观看时间与十分制评分
- 统计：阅读时长、累计页数、近 7 天趋势、最近动态
- 书影记录保存在本机私有 JSON 文件，偏好使用 `shared_preferences`；无需自建账号，Pro 购买使用商店服务

---

## 历史状态（2026-10-17）

- Android / iOS 包名保持 `com.bookmovie.revisit.app`；鸿蒙包名固定为 `com.bookmovie.revisit.app.hm`，APP ID `6917619319382055664`。三端不要求包名完全相同，各端与各自商店及备案登记一致。
- 华为后台已只保留新鸿蒙条目和原包名 Android 条目（最新截图确认）；旧鸿蒙 `6917618245378259017` 和多余安卓 `119391515` 已清理。保留的 Android APP ID 为 `119394849`，不沿用已删除 ID。
- 鸿蒙新包调试/发布签名均构建成功；已通过无线 hdc 安装启动，用户确认 Mate80 / HarmonyOS 7 功能完整、验证通过。旧应用无数据且已卸载，本次无旧包数据迁移需求。
- 发布包：`dist/1.0.0-2/shuying-harmonyos-hm-1.0.0-2.app`；调试包：`dist/1.0.0-2/shuying-harmonyos-hm-debug-1.0.0-2.hap`。本地 `default` 为发布签名、`debug` 为自动调试签名，构建后已恢复默认发布配置。证书及密钥继续保留，不提交密码或私钥。
- 域名已实名、ECS 已购买；**APP 备案已通过**（`粤ICP备2026143055号-2A`），鸿蒙 `.hm` 包名变更已通过；另已提交 `bookmovie-revisit.cn` 网站备案，审核中，通过前不以该域名对外提供 80/443 访问。
- 备案当前鸿蒙包名仍为旧值。当前审核通过后，办理 APP 变更，将鸿蒙运行平台软件包名更新为 `.hm`，核对发布证书公钥/指纹；Android/iOS 原包名保持不变。若退回补正，则在允许编辑时同步修正。
- 发布顺序：当前备案通过且各自验收、材料及商店审核齐备后，优先发布国内 iOS 与 Android；鸿蒙须再等 `.hm` 备案变更通过并同步、完成其余资质与商店审核后发布。鸿蒙不阻塞已满足条件的 iOS/Android，但不承诺商店在变更审核期间必定通过自动核验。
- 未完成：版权材料、真实商店截图/隐私支持页复核、备案号展示与最终候选包；最新版 iOS、Android/HarmonyOS 4、HarmonyOS 6 及正式分发验收；真实支付未验收。**2026-10-27：华为 Android 已审核通过并上架**（HarmonyOS NEXT 设备经卓易通分发，可与原生鸿蒙 `.hm` 版共存），旧的"排除卓易通"结论废止；商店下载安装验收仍待执行。

备案操作依据：[阿里云变更备案](https://help.aliyun.com/zh/icp-filing/basic-icp-service/change-the-record)、[审核状态 FAQ](https://help.aliyun.com/zh/icp-filing/basic-icp-service/support/for-the-record-review-faq)。变更期间原备案内容依旧有效，已备案 App 正常访问不受影响；商店提审仍按其当时核验结果执行。

## 一、目录结构

```
flutter_app/
├── pubspec.yaml
├── lib/
│   ├── main.dart                  入口，注入 Store 与主题
│   ├── models/models.dart         数据模型 + JSON 序列化（uid / Book / Movie / 轮次 / 记录）
│   ├── domain/
│   │   ├── books.dart             书籍状态推导、进度计算、汇总
│   │   ├── movies.dart            电影状态推导
│   │   └── fmt.dart               日期/时长格式化
│   ├── store/app_store.dart       全局状态 + 本地持久化（唯一的存储出入口）
│   ├── theme/app_theme.dart       设计令牌与明暗主题
│   ├── widgets/                   CardBox / Pill / ProgressRing / 表单抽屉 等
│   └── pages/                     书架、书籍详情、电影、电影详情、统计
├── android/                       Android 平台工程（flutter create 生成）
└── tool/
    ├── bootstrap.sh               一键生成三端平台工程
    ├── gen-keystore.ps1           生成 release 签名密钥（Windows）
    └── gen-keystore.sh            生成 release 签名密钥（macOS/Linux）
```

> 迁移说明：`lib/models` + `lib/domain` + `lib/store` 与原 Web 版的
> `src/types.ts` / `src/lib/*.ts` / `src/store.tsx` 是逐函数对应的，业务逻辑没有丢。

---

## 二、环境准备

| 工具 | 用途 | 安装 |
|---|---|---|
| Flutter SDK ≥ 3.22 | 通用三端 | `brew install --cask flutter` 或官网下载 |
| Xcode ≥ 26 | iOS 构建 | App Store，装完执行 `sudo xcode-select -s /Applications/Xcode.app/Contents/Developer` |
| CocoaPods | iOS 依赖 | `sudo gem install cocoapods` |
| Android Studio + JDK 17 | Android 构建 | 官网；SDK Manager 装 Android SDK / Build-Tools |
| DevEco Studio ≥ 5.0 | 鸿蒙签名与上架 | 华为开发者官网 |
| OpenHarmony Flutter SDK | 鸿蒙构建 | 见第五节 |

检查：

```bash
flutter doctor -v
```

`Android toolchain` 与 `Xcode` 两项必须是 ✅。

> ⚠️ Windows 上可以开发和构建 Android（需另装 Android Studio + JDK），但 **iOS 必须 macOS**，
> 鸿蒙出包也建议在 macOS 上配合 DevEco Studio 完成。

---

## 三、生成平台工程

`lib/` 是跨端共享的，`android/ ios/ ohos/` 三个平台目录需要由 Flutter 生成
（平台模板随 SDK 版本变化，由工具生成比手写可靠）。

```bash
# macOS / Linux
cd flutter_app
chmod +x tool/bootstrap.sh
./tool/bootstrap.sh com.bookmovie.revisit.app
```

或者手动执行：

```bash
flutter create --platforms=android,ios --org com.bookmovie.revisit --project-name app .
flutter pub get
```

> 脚本参数是**完整包名**，内部拆成 `--org com.bookmovie.revisit --project-name app`，
> 拼回来正好是 `com.bookmovie.revisit.app`（**上架后不可更改**）。
> Flutter 会把包名最后一段当作项目名，但 `pubspec.yaml` 的 `name: shuying` 不会被改，
> `test/` 里的 `package:shuying` import 不受影响。
> 鸿蒙的 `ohos/` 目录在装好鸿蒙版 SDK 后再生成，见第五节。
>
> 🔴 **千万不要**在已有工程上带 `--overwrite` 重跑 `flutter create`：
> 它会覆盖 `lib/main.dart`、`README.md` 等已有文件（本项目踩过这个坑）。
> 需要重生成时，先生成到临时目录再把 `android/` `ios/` 拷回来。

### 运行

```bash
flutter run                      # 自动选设备
flutter run -d <device-id>       # flutter devices 查看
flutter run -d chrome            # 先在浏览器里看效果（不生成平台包）
```

改 App 显示名称（三端都要设成 `书影温故`）：

- Android：`android/app/src/main/AndroidManifest.xml` 的 `android:label`（**已设置**）
- iOS：`ios/Runner/Info.plist` 的 `CFBundleDisplayName`
- 鸿蒙：`ohos/entry/src/main/resources/base/element/string.json` 的 `app_name`

> App 内 UI 文案已统一为「书影温故」（2026-09-23，共 16 处，`flutter analyze` 零告警）；
> 待真机回归确认首页 / 弹窗标题不溢出，见
> [`docs/三端开发者注册与上架执行流程.md`](docs/三端开发者注册与上架执行流程.md) 第 0.2 节。

改应用图标：把 PNG 放进 `assets/`，用
`dart run flutter_launcher_icons`（需自行添加 `flutter_launcher_icons` 依赖）。

---

## 四、Android 打包

### 1. 生成签名密钥（只做一次，务必备份！）

```powershell
# Windows（交互式：自动找 keytool / Android Studio JBR，生成密钥并自动写出 key.properties）
powershell -ExecutionPolicy Bypass -File tool\gen-keystore.ps1
```

```bash
# macOS / Linux
./tool/gen-keystore.sh
```

**两个脚本都带强保护**：工程根目录存在 `tool/keystore-fingerprint.txt` 时，
脚本会校验本机 `.jks` 是否与登记一致——**避免在另一台机器上误生成新密钥**（那会让 App 无法覆盖安装、备案信息作废）。

| 命令 | 用途 |
|---|---|
| `tool\gen-keystore.ps1`（或 `./tool/gen-keystore.sh`） | 首次生成密钥（带防误生成拦截） |
| `... -Check` （或 `./tool/gen-keystore.sh --check`） | 校验现有 `.jks` 指纹；一致则自动补齐 `android/key.properties` |
| `... -Force` （或 `./tool/gen-keystore.sh --force`） | 明知有正式密钥仍要重新生成（危险） |

**跨机器切换（Windows ↔ macOS）推荐姿势**：
1. 把 `.jks` 用 U 盘 / 网盘拷到新机器的 `~/keys/` 或 `%USERPROFILE%\keys\`
2. 在新机器跑 `-Check`：脚本会算指纹、与登记表比对，一致则**自动写出当前机器路径的 `android/key.properties`**
3. 拷贝过程损坏？`-Check` 会打印 ❌ 不一致，从备份重取
4. 密码记不得？`-Check` 会先问密码；之后从 `android/key.properties` 读

或手动执行 keytool：

```bash
keytool -genkeypair -v \
  -keystore ~/keys/shuyingwengu-release.jks \
  -alias shuyingwengu \
  -keyalg RSA -keysize 2048 -validity 10000
```

> 🔴 **这个 `.jks` 文件丢了，你的 App 就永远无法更新**，只能换包名重新上架。
> 请同时备份到网盘和 U 盘。
> **不要**在新机器上重新生成密钥——会让 App 无法覆盖安装、备案信息作废。

### 2. 签名配置（`android/key.properties`）

脚本会自动生成；手动配置时参考 `android/key.properties.example`：

```properties
storePassword=你的store密码
keyPassword=你的key密码
keyAlias=shuyingwengu
storeFile=/Users/你的用户名/keys/shuyingwengu-release.jks
```

`key.properties` 已被 `.gitignore` 忽略，不要提交。

### 3. 构建配置（`android/app/build.gradle.kts`，已配置好）

工程已内置：检测到 `android/key.properties` 存在时自动用正式签名，
不存在时 release 构建回退 debug 签名（仅供本机调试，不可上架）。

### 4. 构建

```bash
flutter build apk --release --split-per-abi   # 国内安卓市场（体积小，推荐）
flutter build appbundle --release             # Google Play 用 .aab
```

产物：

- `build/app/outputs/flutter-apk/app-arm64-v8a-release.apk`
- `build/app/outputs/bundle/release/app-release.aab`

验证签名：

```bash
keytool -printcert -jarfile build/app/outputs/flutter-apk/app-arm64-v8a-release.apk
```

> 备案时要填的证书 MD5 指纹就来自上面这条命令的输出。

---

## 五、HarmonyOS 打包

鸿蒙**不是** Flutter 官方支持的平台，需要华为维护的 OpenHarmony 分支 SDK。

### 1. 安装鸿蒙版 Flutter

```bash
git clone -b dev https://gitee.com/openharmony-sig/flutter_flutter.git ~/flutter_ohos
export PATH="$HOME/flutter_ohos/bin:$PATH"     # 建议写进 ~/.zshrc
flutter doctor -v                              # 应出现 HarmonyOS toolchain 一项
```

按官方仓库 README 配置 `HOS_SDK_HOME` / DevEco 路径与 `ohpm`、`hvigor`。

### 2. 生成鸿蒙工程

```bash
cd flutter_app
flutter create --platforms ohos --org com.bookmovie.revisit --project-name app .
flutter pub get
flutter run -d <ohos-device-id>
```

### 3. 依赖适配

鸿蒙分支需要插件的 ohos 实现。若 `pub get` 报错或运行时报 `MissingPluginException`，
在 `pubspec.yaml` 末尾加：

```yaml
dependency_overrides:
  shared_preferences_ohos:
    git:
      url: https://gitee.com/openharmony-sig/flutter_packages.git
      path: packages/shared_preferences/shared_preferences_ohos
```

> 仓库地址与目录结构以 OpenHarmony SIG 最新文档为准。
> 本项目的存储被收敛在 `lib/store/app_store.dart` 的两个方法里，
> 万一 `shared_preferences` 不适配，改成 `dart:io` 写文件只需要改这一个文件。

### 4. 签名与出包

证书与 Profile 在 AGC「证书、APP ID 和 Profile」页面创建（`.p12` 密钥库 + `.cer` 证书 + `.p7b` Profile），
然后在 DevEco Studio 打开 `ohos/` 目录：
`File → Project Structure → Signing Configs` 填入证书，或勾选自动签名（需登录华为账号），
最后 `Build → Build Hap(s)/APP(s) → Build APP(s)`，产出 `.app` 用于上架。

```bash
flutter build hap --release          # 输出到 ohos/entry/build/default/outputs/
```

---

## 六、iOS 打包

### 首次：在 Xcode 登录 Apple ID（只需一次）

`ipa` 需要签名证书，本机钥匙串里没有证书时任何命令行打包都会失败，所以首次必须走一次 Xcode 交互：

1. 打开 Xcode → `Settings（⌘,）` → `Accounts` → 左下角 `+` → `Apple ID` → 登录 `<你的AppleID>`
2. 选中刚添加的账号 → 右下角 `Manage Certificates…` → `+` → `Apple Development`
   （若账号已加入付费开发者计划，再加一个 `Apple Distribution`）
3. `open ios/Runner.xcworkspace` → 选中 `Runner` Target → `Signing & Capabilities`
   → 勾选 `Automatically manage signing` → Team 选上面的账号
   → Bundle Identifier 保持 `com.bookmovie.revisit.app`
   → 工程已把 Team 固化进 `project.pbxproj`（`DEVELOPMENT_TEAM = 6D7W6L5VH9`），若以后换账号请重新设置
4. 回到终端执行下面的命令

> 免费账号（Personal Team）不能上架 App Store，只能导出 development 包，且导出前必须先用 USB 或 Wi-Fi
> 连上一台 iPhone 完成设备注册（付费开发者账号无此限制）。

### 之后：一键签名出包

```bash
./tool/ios_ipa.sh              # 自动探测证书：有 Distribution 走 app-store，否则 development
./tool/ios_ipa.sh app-store    # 强制 App Store 分发（需付费开发者账号）
./tool/ios_ipa.sh development  # 免费账号也能用，产出供本机/内测设备安装的 IPA
```

脚本会自动：列出钥匙串中的签名证书 → 判定导出方式 → 从证书的 OU 字段提取 Team ID
→ 生成 `ios/ExportOptions.plist` → `flutter build ipa --release`。
产物：`build/ios/ipa/书影温故.ipa`。

### 图形化上架

`Product → Archive` → `Distribute App` → `App Store Connect` → `Upload`，
再到 [App Store Connect](https://appstoreconnect.apple.com) 填资料、提交审核。

> 无签名证书时也能先出归档备用：
> `xcodebuild -workspace ios/Runner.xcworkspace -scheme Runner -sdk iphoneos -configuration Release archive -archivePath build/ios/Runner.xcarchive CODE_SIGNING_ALLOWED=NO`
> 之后在 Xcode → `Window → Organizer` 里选中该归档，登录后 `Distribute App` 重签导出。

---

## 七、发布上架

> 本节只是**出包速览**。完整的发布前流程（账号注册、软著、备案、商店提交）
> 见仓库根目录 [`发布前操作手册.md`](../发布前操作手册.md)。
### 第 0 步之前：一键构建三端 Release

日常出包直接跑脚本即可，无需记上面四、五、六节的命令：

```bash
./tool/release.sh            # 三端全量
./tool/release.sh android    # APK + AAB
./tool/release.sh ios        # IPA（需 Xcode 已登录开发者账号）
./tool/release.sh ohos       # HAP
```

产物：

| 端 | 产物 |
|---|---|
| Android | `build/app/outputs/flutter-apk/app-release.apk`、`build/app/outputs/bundle/release/app-release.aab` |
| iOS | `build/ios/ipa/书影温故.ipa` |
| HarmonyOS | `ohos/entry/build/default/outputs/default/entry-default-signed.hap` |

> iOS 首次出包必须先手工做一次：Xcode → Settings → Accounts 添加 Apple ID，
> 再打开 `ios/Runner.xcworkspace` 把 Runner target 的 Team 选上。之后脚本就能自动签名。

### 第 0 步：中国大陆的硬性前置资质（三端都要）

| 资质 | 说明 | 成本 |
|---|---|---|
| **软件著作权（软著）** | 国内应用市场基本强制。走中国版权保护中心（30~60 工作日，官费 0 元），或**易版权平台的「电子版权认证证书」**（10~15 工作日，华为侧认可，常有免费额度） | 自办 0 元；加急代办 300~1500 元 |
| **APP 备案（工信部）** | 2023 年 9 月起强制。通过你的云服务商（阿里云/腾讯云）代提交，需实名 + 已备案域名或云资源 | 免费，约 1~20 个工作日 |
| **隐私政策 URL** | 必须能公网访问。本 App 只在本机存储数据、不联网上传，写起来很简单 | 免费 |

备案号形如 `粤ICP备xxxxxxxx号-1A`，**App Store 中国区、华为应用市场、国内安卓市场都要填**。

### 第 0.5 步：上架截图

已写好一键截图脚本，基于 iPhone 17 Pro Max（6.9"）模拟器自动生成 6.9" / 6.5" / Android 9:16 / 鸿蒙 9:16 四组尺寸：

```bash
cd flutter_app
./tool/generate_screenshots.sh
```

截图会用 `SHUYING_SCREENSHOT=true` + `SHUYING_TAB=n` 跳过隐私门并直达指定 Tab，
输出到 `store/screenshots/`。需要安装 Pillow：

```bash
pip3 install Pillow
```

> 脚本会把模拟器状态栏统一为 09:41、满电、满信号。iPad / 平板截图或细节页截图暂时需要手动补拍。

隐私政策最小可用模板（托管到 GitHub Pages / 任意静态站即可）：

```markdown
# 书影温故 隐私政策

本应用不收集、不上传、不共享任何个人信息。
您创建的书籍、电影与记录数据仅保存在您设备的本地存储中，
卸载应用即会一并删除。本应用不含任何广告与第三方统计 SDK。

如对本政策有疑问，请联系：380174722@qq.com
```

### iOS App Store

1. 加入 [Apple Developer Program](https://developer.apple.com/programs/)：688 元/年（个人）
2. App Store Connect → 我的 App → 新建 App（记录 Bundle ID）
3. 上传包 → TestFlight 内测 → 提交审核（一般 1–3 天）
4. 中国区需在「App 信息」填写 ICP 备案号
5. 审核要点：必须有可访问的隐私政策；无账号体系则不需要「删除账号」入口

### Android 国内渠道

| 渠道 | 地址 | 费用 |
|---|---|---|
| 华为 AppGallery | developer.huawei.com | 免费 |
| 小米应用商店 | dev.mi.com | 免费 |
| OPPO 开放平台 | open.oppomobile.com | 免费 |
| vivo 开放平台 | dev.vivo.com.cn | 免费 |
| 荣耀开发者 | developer.honor.com | 免费 |
| 应用宝（腾讯） | open.qq.com | 免费 |

每家都要单独注册、实名、单独提交 APK + 软著 + 备案号 + 隐私政策。
华为应用市场对个人开发者的部分品类有限制，工具类一般没问题。

> Google Play 需 25 美元一次性费用，且新政策要求组织账号或完成测试门槛，
> 面向国内用户可以不做。

### HarmonyOS 应用市场

1. [华为开发者联盟](https://developer.huawei.com/consumer/cn/) 实名认证
2. [AppGallery Connect](https://developer.huawei.com/consumer/cn/service/josp/agc/index.html) → 我的应用 → 新建应用，**平台选 HarmonyOS**
3. 上传 `.app` 包 → 填资料（软著、备案号、隐私政策）→ 提交审核
4. ⚠️ 鸿蒙应用与 Android 应用在 AGC 里是**两个独立条目**，要分别过审

### 内测分发

- iOS：TestFlight
- Android：各市场「内部测试」轨道，或 Firebase App Distribution
- 鸿蒙：AGC 邀请内测 / DevEco 直连真机

---

## 八、发布前检查清单

- [ ] Android/iOS 为 `com.bookmovie.revisit.app`；鸿蒙为 `com.bookmovie.revisit.app.hm`，分别与平台及备案登记匹配
- [ ] 签名密钥已生成并**异地备份**（Android `.jks`、鸿蒙 `.p12`，丢了无法更新）
- [ ] App 名称 `书影温故`、图标、启动图已替换，代码内 UI 文案也已统一
- [ ] 版本号 `pubspec.yaml` 的 `version:`（`1.0.0+7`，构建号固定为用户指定正式号 6 +1，重复编译保持不动）
- [ ] 各尺寸截图已准备（iOS 需 6.7"/6.5"/5.5" 等，Android 各市场要求不同）
- [ ] 隐私政策 URL 可公网访问（App 内文本与公网版一致）
- [ ] 软著证书、备案号已拿到
- [ ] 真机回归：新增/编辑/删除书籍、记录阅读、读完、再读一次、补记往期、电影全流程
- [ ] 明暗主题都正常

---

## 九、常见坑

| 现象 | 原因 / 解决 |
|---|---|
| iOS 构建报 `Podfile` 错误 | `cd ios && pod install --repo-update` |
| iOS `xcodebuild` 报 `Found no destinations` / `iOS 26.0 is not installed` | Xcode 的 iOS 平台组件没装全（`Xcode.app/.../iPhoneOS.platform/DeviceSupport` 里没有对应版本）。Xcode → Settings → Components 安装 iOS 26.0，或重装 Xcode |
| iOS `xcodebuild archive` 报 `The sandbox is not in sync with the Podfile.lock` | `ios/Pods/Manifest.lock` 缺失，先 `cd ios && pod install` |
| iOS `flutter build ipa` 报「No signing certificate」 | 钥匙串无证书，按第六节在 Xcode 登录 Apple ID 并生成证书 |
| 只想出归档、暂不签名 | archive 时加 `CODE_SIGNING_ALLOWED=NO CODE_SIGN_IDENTITY=""` |
| Android 报 `minSdkVersion` 冲突 | 在 `android/app/build.gradle.kts` 提高 `minSdk` 到 23+ |
| 鸿蒙运行报 `MissingPluginException` | 插件缺 ohos 实现，见第五节第 3 点 |
| 应用市场驳回「缺少备案」 | 先把备案办下来，没有捷径 |
| 升级版本后 iOS 上传报「构建号重复」 | 报告用户确认正式基线；不得自动改号，当前候选号固定 7 |
| 在已有工程重跑 `flutter create --overwrite` 导致文件被覆盖 | 从 git 恢复，或生成到临时目录再拷贝平台目录 |
| `flutter create` 后 `main.dart` 变成计数器 Demo | 同上，`--overwrite` 会覆盖已有文件 |
| 数据丢失 | 数据在本机，卸载即清除。后续如需云同步，改 `app_store.dart` 即可接入 |
| 鸿蒙分支 `flutter pub get` 报 `requires your app to be migrated to the Android embedding v2` | 鸿蒙 Flutter（3.7.12）只识别 Groovy 的 `android/build.gradle`，本项目用的是 `build.gradle.kts`，于是把 App 误判成 embedding v1。已用根目录 `android/AndroidManifest.xml`（声明 `flutterEmbedding=2`）绕过，别删 |
| Android `compileRelease` 报 `cannot find symbol class Registrar` | `shared_preferences_android` 2.2.x 还引用已移除的 v1 embedding。已改为使用鸿蒙 fork 的本地副本并删除 `registerWith` |
| Android 报 `compileSdk 34 or later of the Android APIs` | 鸿蒙 fork 的 `shared_preferences_android` 原为 `compileSdkVersion 33`，已提到 35 |
| 鸿蒙编译报 `The method 'withValues' isn't defined for the class 'Color'` | `withValues` 是 Dart 3.27+ API，鸿蒙 Flutter 仍是 Dart 2.19，一律改用 `withOpacity()` |
| 鸿蒙编译报 `Cannot invoke a non-'const' constructor where a const expression is expected` | Dart 2.19 的 const 上下文比 Dart 3 严格，去掉外层 `const`，给需要保持常量的子元素显式加 `const` |
| 鸿蒙构建卡在 `[safe-delete][SAFE_DELETE_BULK_CONFIRM_REQUIRED]` | 待删除文件超 500 时在等人工确认。先 `rm -rf ohos/oh_modules`，再用 `yes | flutter build hap --release` 自动确认 |
| 改写 `lib/` 后三端产物不一致 | 三端都要重新构建：`./tool/release.sh android`、`./tool/release.sh ohos`、iOS 归档/打包 |

---

## 十、参考链接

- Flutter 官方：https://docs.flutter.dev/deployment
- OpenHarmony Flutter 分支：https://gitee.com/openharmony-sig/flutter_flutter
- 华为 AGC 上架指引：https://developer.huawei.com/consumer/cn/doc/app/agc-help-releaseapkrpk-0000001106463276
- APP 备案指引（华为）：https://developer.huawei.com/consumer/cn/doc/app/50130
- 苹果 App Store Connect 帮助：https://developer.apple.com/cn/help/app-store-connect/

## 2026-10-02 候选版本 1.0.0+2

免费核心功能与 Pro 年度回顾、三端 JSON 文件合并、本地数据可靠性及隐私文案已更新。iOS / Android / 鸿蒙构建已验证；购买商品配置、支付真机测试和鸿蒙零售设备签名待完成。参见 [Pro 与跨端备份实施进度](../store/Pro与跨端备份实施进度.md)。

鸿蒙发布目标已调整为最低 HarmonyOS 6、重点验证 HarmonyOS 7（Mate 80）；HarmonyOS 5 不纳入首发支持范围。现有 OpenHarmony API 15 HAP 仍为未验证设备兼容性的历史候选包，正式适配需升级评估官方套件、配置华为签名并在 6/7 真机验收。

### Android 渠道包（2026-10-06）

- 国内安卓渠道：`flutter build apk --release --flavor direct`。产物 `build/app/outputs/flutter-apk/app-direct-release.apk`，不包含 Google Play Billing；当前不开放 Pro 购买。
- Google Play：`flutter build appbundle --release --flavor play`。产物 `build/app/outputs/bundle/playRelease/app-play-release.aab`，保留 Play Billing，商品与真实交易仍需后台配置和验收。
- 两个安卓渠道沿用同一包名和本机签名，不适合在同一安卓环境并存；各商店实际分发签名需单独核对。
- 卓易通不在支持和发布范围内，不安排相关适配或安装验收。

鸿蒙包名迁移（2026-10-17）：已创建新 APP ID `6917619319382055664`，工程改为 `com.bookmovie.revisit.app.hm`。匹配的新调试/发布 Profile 均已生成并构建验证，Mate80功能验收通过；旧后台条目已清理，Android原包名已绑定；正式上架前仍须更新鸿蒙备案信息。原 Android/iOS 包名及备份 JSON 协议保持不变。
