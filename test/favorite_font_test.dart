import 'package:flutter_test/flutter_test.dart';
import 'package:tvcleanzer/models/launcher_look.dart';

void main() {
  test('favorites heading uses regular for legacy settings and clamps invalid indices', () {
    expect(const LauncherLook().favoriteFont, 2);
    expect(LauncherLook.fromMap({}).favoriteFont, 2);
    expect(LauncherLook.fromMap({'favoriteFont': '7'}).favoriteFont, 4);
    expect(LauncherLook.fromMap({'favoriteFont': '-1'}).favoriteFont, 0);
  });

  test('all five heading styles survive export, editing and TV sync independently of the clock', () {
    for (var i = 0; i < 5; i++) {
      final look = const LauncherLook(clockFont: 1).copyWith(favoriteFont: i);
      expect(LauncherLook.fromMap(look.toJson()).favoriteFont, i);
      expect(look.extras, contains('--ei favoriteFont $i '));
      expect(look.copyWith(titleSize: 0).favoriteFont, i);
      expect(look.clockFont, 1);
    }
  });
}
