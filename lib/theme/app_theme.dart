import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class AppColors {
  static const bg       = Color(0xFF101010);
  static const bgCard   = Color(0xFF1A1A1A);
  static const bgLight  = Color(0xFFF4F4F4);
  static const accent   = Color(0xFFF2F2F2);
  static const accentDim= Color(0x1AFFFFFF);
  static const fg       = Color(0xFFF3F3F3);
  static const fgMid    = Color(0xFFB8B8B8);
  static const fgMuted  = Color(0xFF989898); // ≥4:1 on bgCard: owners could not read the old grey
  static const danger   = Color(0xFFEF4444);
  static const warn     = Color(0xFFF59E0B);
  static const ok       = Color(0xFF22C55E);
  static const cardBd   = Color(0x14FFFFFF);
}

class AppTheme {
  AppTheme._();
  static ThemeData buildTheme() => _buildTheme();
}

ThemeData _buildTheme() {
  final base = ThemeData.dark(useMaterial3: true);
  final text  = GoogleFonts.dmSansTextTheme(base.textTheme).apply(
    bodyColor: AppColors.fg, displayColor: AppColors.fg,
  );

  return base.copyWith(
    colorScheme: const ColorScheme.dark(
      primary: AppColors.accent,
      onPrimary: AppColors.bg,
      secondary: AppColors.fgMid,
      onSecondary: AppColors.bg,
      surfaceTint: Colors.transparent,
      surface:   AppColors.bgCard,
      onSurface: AppColors.fg,
      error:     AppColors.danger,
    ),
    scaffoldBackgroundColor: AppColors.bg,
    textTheme: text,
    cardTheme: CardThemeData(
      color:        AppColors.bgCard,
      elevation:    0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.cardBd),
      ),
    ),
    appBarTheme: AppBarTheme(
      backgroundColor: AppColors.bg,
      foregroundColor: AppColors.fg,
      elevation: 0,
      titleTextStyle: GoogleFonts.syne(
        fontSize: 20, fontWeight: FontWeight.w800,
        color: AppColors.fg, letterSpacing: -0.5,
      ),
    ),
    filledButtonTheme: FilledButtonThemeData(
      style: FilledButton.styleFrom(
        backgroundColor:  AppColors.accent,
        foregroundColor:  AppColors.bg,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        textStyle: GoogleFonts.dmSans(fontWeight: FontWeight.w600, fontSize: 15),
        padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
      ),
    ),
  );
}
