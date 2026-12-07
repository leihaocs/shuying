import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:provider/provider.dart';

import '../services/pro_store.dart';
import '../store/app_store.dart';
import '../theme/app_theme.dart';
import '../widgets/bits.dart';
import '../widgets/sheets.dart';
import 'data_backup_page.dart';
import 'pro_page.dart';
import 'privacy_policy_page.dart';
import 'support_page.dart';
import 'usage_guide_page.dart';

/* ------------------------------------------------------------------ */
/* 版本信息                                                            */
/* ------------------------------------------------------------------ */

/// 已缓存的版本 Future，避免每次 rebuild 都重新发起异步调用。
Future<String>? _versionFuture;

/// 版本号由构建脚本注入：`--dart-define=APP_VERSION=1.0.0 (1)`（见 tool/release.sh）。
///
/// 这里不用 package_info_plus：它的 Android 实现要求 compileSdk 34+，Windows 实现
/// 依赖 win32 5.x，与本项目为鸿蒙（Dart 2.19）锁定的 win32 4.1.4 直接冲突，
/// 会让三端都构建失败。dart-define 零依赖，三端行为完全一致。
///
/// 版本号的唯一来源仍是 `pubspec.yaml` 的 `version`，脚本构建时读取并注入，
/// 所以**改版本只需改 pubspec.yaml 一行**。
const String _kAppVersion =
    String.fromEnvironment('APP_VERSION', defaultValue: '开发版本（未注入）');

Future<String> _appVersion() {
  _versionFuture ??= Future<String>.value(_kAppVersion);
  return _versionFuture!;
}

/// 「设置 / 关于」页。
///
/// 提供：
///   - 主题切换（与 Books 页面顶部那颗按钮等价，便于在 App 内也能切换）
///   - 隐私政策入口（跳转应用内 [PrivacyPolicyPage]）
///   - 撤回隐私政策同意（用于重新触发首次启动引导）
///   - 清空所有数据
class SettingsPage extends StatelessWidget {
  const SettingsPage({super.key, this.asTab = false});
  final bool asTab;

  @override
  Widget build(BuildContext context) {
    final c = AppColors.of(context);
    final store = context.watch<AppStore>();
    final pro = context.watch<ProStore>();

    return Scaffold(
      backgroundColor: c.bg,
      body: SafeArea(
          child: Column(
        children: [
          NavBar(title: '设置', showBack: !asTab),
          Expanded(
            child: ListView(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 32),
              children: [
                CardBox(
                    child: _TapRow(
                  icon: Icons.auto_awesome,
                  title: pro.isPro || pro.purchasesEnabled
                      ? 'Pro · 高级功能'
                      : '高级功能预览',
                  trailing: const Icon(Icons.chevron_right),
                  onTap: () => Navigator.push(context,
                      MaterialPageRoute<void>(builder: (_) => const ProPage())),
                )),
                const SizedBox(height: 18),
                const _SectionHeader('外观'),
                CardBox(
                  child: _TapRow(
                    icon: Icons.brightness_6_rounded,
                    title: '主题模式',
                    trailing: Text(
                      _themeLabel(store.themeMode),
                      style: TextStyle(fontSize: 13, color: c.text3),
                    ),
                    onTap: () async {
                      final mode = await showModalBottomSheet<ThemeMode>(
                        context: context,
                        useSafeArea: true,
                        builder: (ctx) => SafeArea(
                            child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            for (final mode in [
                              ThemeMode.system,
                              ThemeMode.light,
                              ThemeMode.dark
                            ])
                              ListTile(
                                title: Text(_themeLabel(mode)),
                                selected: mode == store.themeMode,
                                leading: Icon(mode == store.themeMode
                                    ? Icons.radio_button_checked
                                    : Icons.radio_button_off),
                                onTap: () => Navigator.pop(ctx, mode),
                              ),
                          ],
                        )),
                      );
                      if (mode != null) store.setThemeMode(mode);
                    },
                  ),
                ),
                const SizedBox(height: 18),
                const _SectionHeader('隐私'),
                CardBox(
                  padding: EdgeInsets.zero,
                  child: Column(
                    children: [
                      _TapRow(
                        icon: Icons.description_outlined,
                        title: '隐私政策',
                        trailing: Icon(
                          Icons.chevron_right_rounded,
                          color: c.text3,
                        ),
                        onTap: () => Navigator.of(context).push(
                          MaterialPageRoute<void>(
                            builder: (_) => const PrivacyPolicyPage(),
                          ),
                        ),
                      ),
                      _Divider(),
                      _TapRow(
                        icon: Icons.undo_rounded,
                        title: '撤回隐私政策同意',
                        destructive: true,
                        trailing: Icon(
                          Icons.chevron_right_rounded,
                          color: c.text3,
                        ),
                        onTap: () => _confirmResetConsent(context),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 18),
                const _SectionHeader('数据'),
                CardBox(
                  padding: EdgeInsets.zero,
                  child: _TapRow(
                    icon: Icons.import_export_rounded,
                    title: '导出 / 导入记录',
                    trailing: Icon(Icons.chevron_right_rounded, color: c.text3),
                    onTap: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                        builder: (_) => const DataBackupPage(),
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 8),
                CardBox(
                  padding: EdgeInsets.zero,
                  child: _TapRow(
                    icon: Icons.delete_outline_rounded,
                    title: '清空所有数据',
                    destructive: true,
                    trailing: Icon(Icons.chevron_right_rounded, color: c.text3),
                    onTap: () => _confirmClearAll(context),
                  ),
                ),
                const SizedBox(height: 6),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 4),
                  child: Text(
                    '提示：所有数据仅保存在这台设备上，'
                    '撤回同意不会删除记录；清空数据前请先导出 JSON 备份。',
                    style:
                        TextStyle(fontSize: 11.5, color: c.text3, height: 1.6),
                  ),
                ),
                const SizedBox(height: 24),
                const _SectionHeader('帮助'),
                CardBox(
                    child: _TapRow(
                  icon: Icons.menu_book_outlined,
                  title: '使用说明',
                  trailing: const Icon(Icons.chevron_right_rounded),
                  onTap: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                          builder: (_) => const UsageGuidePage())),
                )),
                const SizedBox(height: 8),
                CardBox(
                  child: _TapRow(
                    icon: Icons.help_outline_rounded,
                    title: '帮助与支持',
                    trailing: const Icon(Icons.chevron_right_rounded),
                    onTap: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                          builder: (_) => const SupportPage()),
                    ),
                  ),
                ),
                const SizedBox(height: 18),
                const _SectionHeader('关于'),
                CardBox(
                  child: Column(
                    children: [
                      const _InfoRow(label: '应用名称', value: '书影温故'),
                      const SizedBox(height: 8),
                      const _InfoRow(label: '英文名称', value: 'Reel & Read'),
                      const SizedBox(height: 8),
                      FutureBuilder<String>(
                        future: _appVersion(),
                        builder: (context, snap) => _InfoRow(
                          label: '版本',
                          value: snap.data ?? '—',
                        ),
                      ),
                      const SizedBox(height: 8),
                      if (const String.fromEnvironment('FLUTTER_APP_FLAVOR') ==
                          'huawei')
                        _HuaweiUpdateButton(),
                      const _InfoRow(
                        label: '隐私政策版本',
                        value: PrivacyPolicyPage.version,
                      ),
                      const SizedBox(height: 12),
                      const Text('APP 备案号'),
                      const SelectableText('粤ICP备2026143055号-2A'),
                      TextButton(
                        onPressed: () async {
                          const url = 'https://beian.miit.gov.cn/';
                          try {
                            const channel =
                                MethodChannel('com.bookmovie.revisit/backup');
                            if (await channel
                                    .invokeMethod<bool>('openFiling') ==
                                true) {
                              return;
                            }
                          } catch (_) {
                            // 无浏览器或旧原生通道时，保留手动查询方式。
                          }
                          await Clipboard.setData(
                              const ClipboardData(text: url));
                          if (context.mounted) {
                            showToast(context, '无法打开浏览器，已复制工信部备案查询网址');
                          }
                        },
                        child: const Text('工信部备案查询'),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 12),
                Center(
                  child: Text(
                    '— Made with care —',
                    style: TextStyle(fontSize: 11.5, color: c.text3),
                  ),
                ),
              ],
            ),
          ),
        ],
      )),
    );
  }

  String _themeLabel(ThemeMode mode) => mode == ThemeMode.system
      ? '随系统'
      : mode == ThemeMode.dark
          ? '深色'
          : '浅色';

  Future<void> _confirmResetConsent(BuildContext context) async {
    final ok = await confirmSheet(
      context,
      title: '撤回隐私政策同意？',
      message: '撤回后下次启动书影温故会再次显示隐私政策，需要你重新同意才能继续使用。'
          '本操作不会清空你的阅读 / 观影记录。',
      confirmText: '撤回同意',
    );
    if (ok && context.mounted) {
      context.read<AppStore>().resetPrivacyConsent();
    }
  }

  Future<void> _confirmClearAll(BuildContext context) async {
    final ok = await confirmSheet(
      context,
      title: '清空所有数据？',
      message: '会永久删除这台设备上的所有书籍、电影、阅读 / 观影记录，且无法找回。',
      confirmText: '永久删除',
    );
    if (ok && context.mounted) {
      final store = context.read<AppStore>();
      store.clearAll();
      final saved = await store.flush();
      if (context.mounted) {
        showToast(context, saved ? '已清空所有数据' : '清空尚未保存成功，请重试保存');
      }
    }
  }
}

/* ------------------------------------------------------------------ */
/* 通用小块                                                            */
/* ------------------------------------------------------------------ */

class _SectionHeader extends StatelessWidget {
  const _SectionHeader(this.text);

  final String text;

  @override
  Widget build(BuildContext context) {
    final c = AppColors.of(context);
    return Padding(
      padding: const EdgeInsets.fromLTRB(2, 0, 2, 8),
      child: Text(
        text,
        style: TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w600,
          color: c.text3,
          letterSpacing: 0.6,
        ),
      ),
    );
  }
}

class _TapRow extends StatelessWidget {
  const _TapRow({
    required this.icon,
    required this.title,
    this.trailing,
    this.onTap,
    this.destructive = false,
  });

  final IconData icon;
  final String title;
  final Widget? trailing;
  final VoidCallback? onTap;
  final bool destructive;

  @override
  Widget build(BuildContext context) {
    final c = AppColors.of(context);
    final color = destructive ? c.danger : c.text;
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(14),
      child: Padding(
        padding: const EdgeInsets.fromLTRB(14, 14, 14, 14),
        child: Row(
          children: [
            Icon(icon, size: 19, color: color),
            const SizedBox(width: 12),
            Expanded(
              child: Text(
                title,
                style: TextStyle(
                  fontSize: 14.5,
                  fontWeight: FontWeight.w500,
                  color: color,
                ),
              ),
            ),
            if (trailing != null) trailing!,
          ],
        ),
      ),
    );
  }
}

class _Divider extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    final c = AppColors.of(context);
    return Padding(
      padding: const EdgeInsets.only(left: 45),
      child: Divider(height: 1, color: c.border),
    );
  }
}

class _InfoRow extends StatelessWidget {
  const _InfoRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final c = AppColors.of(context);
    return Row(
      children: [
        Expanded(
            child: Text(
          label,
          style: TextStyle(fontSize: 13, color: c.text3),
        )),
        const SizedBox(width: 12),
        Flexible(
            child: Text(
          value,
          textAlign: TextAlign.right,
          style: TextStyle(
            fontSize: 13,
            color: c.text,
            fontWeight: FontWeight.w500,
          ),
        )),
      ],
    );
  }
}

class _HuaweiUpdateButton extends StatefulWidget {
  @override
  State<_HuaweiUpdateButton> createState() => _HuaweiUpdateButtonState();
}

class _HuaweiUpdateButtonState extends State<_HuaweiUpdateButton> {
  bool _checking = false;

  Future<void> _check() async {
    setState(() => _checking = true);
    String? message;
    try {
      const channel = MethodChannel('com.bookmovie.revisit/purchases');
      message = await channel.invokeMethod<String>('checkAppUpdate');
    } on PlatformException catch (e) {
      message = e.message ?? '暂时无法检查更新';
    } on MissingPluginException {
      message = '当前版本未提供更新服务';
    } finally {
      if (mounted) setState(() => _checking = false);
    }
    if (mounted && message != null) {
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(message)));
    }
  }

  @override
  Widget build(BuildContext context) => TextButton(
        onPressed: _checking ? null : _check,
        child: Text(_checking ? '正在检查…' : '检查更新'),
      );
}
