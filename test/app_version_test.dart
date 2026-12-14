import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:tvcleanzer/services/app_log.dart';

/// The «?» report prints [appVersion], matching the public version in pubspec.yaml.
void main() {
  test('appVersion = pubspec version', () {
    final pub = File('pubspec.yaml').readAsStringSync();
    final v = RegExp(r'^version:\s*([^+\s]+)\+', multiLine: true).firstMatch(pub)!.group(1)!;
    expect(appVersion, v);
  });
}
